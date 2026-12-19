package com.stagelink.api.reservation.service;

import com.stagelink.api.cancellation.entity.CancellationPolicy;
import com.stagelink.api.cancellation.repository.CancellationPolicyRepository;
import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.payment.entity.Payment;
import com.stagelink.api.payment.entity.PaymentHistory;
import com.stagelink.api.payment.repository.PaymentRepository;
import com.stagelink.api.payment.repository.PaymentHistoryRepository;
import com.stagelink.api.performance.entity.*;
import com.stagelink.api.performance.repository.*;
import com.stagelink.api.performance.service.PerformanceService;
import com.stagelink.api.reservation.dto.*;
import com.stagelink.api.reservation.entity.*;
import com.stagelink.api.reservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

// 회차별 좌석 상태 조회, 좌석 선점 및 예매 관련 업무를 담당한다.
// 좌석 선점 시 회원과 좌석에 비관적 잠금을 적용하여 동시성 문제를 방지한다.
// 예매 주문, 예매 상세 및 좌석 상태 변경은 하나의 트랜잭션에서 처리한다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    private final SessionSeatRepository sessionSeatRepository;
    private final SeatRepository seatRepository;
    private final SeatGradeRepository seatGradeRepository;
    private final SessionPriceRepository sessionPriceRepository;
    private final PerformanceService performanceService;
    private final MemberRepository memberRepository;
    private final com.stagelink.api.member.service.RestrictionService restrictions;
    private final ReservationRepository reservationRepository;
    private final ReservationItemRepository reservationItemRepository;
    private final CancellationPolicyRepository cancellationPolicyRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;

    // 선점 만료 대상 주문을 각각 독립적인 트랜잭션으로 처리하기 위한 트랜잭션 관리자
    private final PlatformTransactionManager transactionManager;

    // 좌석 선점 유지 시간(분)
    private static final long HOLD_MINUTES = 10;


    // ==================================================
    // 1. 회차별 판매 좌석 조회
    // ==================================================

    // 회차별 판매 좌석 및 예매 가능 여부 조회
    // performance, performance_session, session_seat, seat, seat_grade, session_price 테이블을 이용한다.
    // 회차별 좌석 상태에 물리적 좌석 위치, 좌석 등급 및 판매가격을 결합하여 반환한다.
    // 연동 대상 화면: 예매 좌석 선택 페이지(ReservationSeat.jsx)
    public List<SessionSeatDTO> selectSessionSeatList(Long sessionId) {

        // PerformanceService의 기존 메서드를 재사용하여 회차 존재 여부와 공연 공개 여부를 검증한다.
        PerformanceSession session = performanceService.findNonDraftSession(sessionId);
        Performance performance = performanceService.findPublishedPerformance(session.getPerformanceId());

        // session_seat 테이블에서 해당 회차에 배정된 전체 판매 좌석을 조회한다.
        // 선점, 판매 완료 및 판매 제한 좌석도 화면에 표시해야 하므로 상태 조건은 적용하지 않는다.
        List<SessionSeat> sessionSeats = sessionSeatRepository.findBySessionIdOrderBySessionSeatIdAsc(sessionId);

        // seat 테이블에서 회차별 판매 좌석에 해당하는 물리적 좌석 정보를 일괄 조회한다.
        // seat_id를 Map의 키로 사용하여 좌석별 반복적인 DB 조회를 방지한다.
        Map<Long, Seat> seats = seatRepository.findAllById(
                        sessionSeats.stream().map(SessionSeat::getSeatId).distinct().toList())
                .stream().collect(Collectors.toMap(Seat::getSeatId, seat -> seat));

        // seat_grade 테이블에서 해당 회차에 사용된 좌석 등급 정보를 일괄 조회한다.
        // 동일한 등급을 중복 조회하지 않도록 distinct()를 사용한다.
        Map<Long, SeatGrade> grades = seatGradeRepository.findAllById(
                        sessionSeats.stream().map(SessionSeat::getGradeId).distinct().toList())
                .stream().collect(Collectors.toMap(SeatGrade::getGradeId, grade -> grade));

        // session_price 테이블에서 회차별 기본 판매가격을 조회한다.
        // 동일 회차에서는 등급별 가격이 유일하므로 grade_id를 Map의 키로 사용한다.
        Map<Long, SessionPrice> prices = sessionPriceRepository.findBySessionIdOrderByGradeIdAsc(sessionId)
                .stream().collect(Collectors.toMap(SessionPrice::getGradeId, price -> price));

        // 서버의 현재 UTC 시각을 기준으로 회차의 예매 가능 기간을 확인한다.
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // OPEN 상태이면서 예매 시작 시각 이상, 예매 마감 시각 미만인 경우 예매 가능 상태로 판단한다.
        boolean bookingOpen = "OPEN".equals(session.getStatus())
                && !now.isBefore(session.getBookingOpensAt())
                && now.isBefore(session.getBookingClosesAt());

        List<SessionSeatDTO> result = new ArrayList<>();

        // 각 회차별 판매 좌석에 물리적 좌석, 좌석 등급 및 판매가격 정보를 연결한다.
        for (SessionSeat sessionSeat : sessionSeats) {
            Seat seat = seats.get(sessionSeat.getSeatId());
            SeatGrade grade = grades.get(sessionSeat.getGradeId());
            SessionPrice price = prices.get(sessionSeat.getGradeId());

            // 좌석 구성에 필요한 물리적 좌석, 등급 및 가격 정보의 존재 여부를 검증한다.
            // FK만으로 보장되지 않는 공연장 일치 여부와 공연별 좌석 등급 일치 여부도 검증한다.
            // 내부 데이터의 무결성 위반이므로 잘못된 요청이 아닌 HTTP 500으로 처리한다.
            if (seat == null || grade == null || price == null
                    || !performance.getVenueId().equals(seat.getVenueId())
                    || !performance.getPerformanceId().equals(grade.getPerformanceId())) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "회차별 좌석 정보가 올바르지 않습니다.");
            }

            // 회차가 예매 가능한 기간에 있고 물리적 좌석과 등급이 모두 활성 상태이며,
            // 해당 회차별 좌석의 판매 상태가 AVAILABLE인 경우에만 예매 가능으로 판단한다.
            // 이 값은 조회 시점의 화면 표시용이며 실제 좌석 선점을 보장하지 않는다.
            boolean bookable = bookingOpen
                    && "ACTIVE".equals(seat.getStatus())
                    && "ACTIVE".equals(grade.getStatus())
                    && "AVAILABLE".equals(sessionSeat.getStatus());

            // 검증 및 정보 결합을 완료한 판매 좌석을 DTO로 변환하여 결과 목록에 추가한다.
            result.add(toDTO(sessionSeat, seat, grade, price, bookable));
        }

        return result;
    }


    // ==================================================
    // 2. 좌석 선점 및 예매 주문 생성
    // ==================================================

    // 회원이 선택한 회차별 판매 좌석을 선점하고 결제 대기 상태의 예매 주문을 생성한다.
    // member, performance, performance_session, session_seat, seat, seat_grade,
    // session_price, cancellation_policy, reservation, reservation_item 테이블을 이용한다.
    // 연동 대상 화면: 예매 좌석 선택 페이지(ReservationSeat.jsx)
    //
    // 처리 순서: 회원 잠금 → 멱등성 확인 → 좌석 잠금 → 예매 조건 검증
    // → 취소 정책 및 판매가격 확인 → 예매 주문 생성 → 예매 상세 생성 → 좌석 상태 변경
    //
    // 클래스의 읽기 전용 트랜잭션 설정을 재정의하여 데이터 변경을 허용한다.
    // 주문, 상세 및 좌석 상태를 하나의 트랜잭션에서 변경한다.
    // 처리 도중 RuntimeException이 발생하면 전체 작업을 롤백한다.
    @Transactional
    public ReservationDTO holdSeats(Long sessionId, SeatHoldRequestDTO request, Principal principal) {

        // 1. 로그인 회원 확인 및 회원 단위 비관적 잠금
        // member.login_id를 Principal의 로그인 ID와 비교하여 실제 예매 회원을 확인한다.
        // 동일 회원의 동시 요청을 직렬화하여 예매 한도 초과 및 중복 주문 생성을 방지한다.
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        Member member = memberRepository.findMemberByLoginId(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "회원 정보를 찾을 수 없습니다."));

        if (!"ACTIVE".equals(member.getStatus())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "예매할 수 없는 회원입니다.");
        }

        restrictions.validateRestriction(member.getMemberId(), "BOOKING");

        // 2. 요청 좌석 ID 검증 및 숫자 PK 오름차순 정렬
        // 문자열 ID를 Long으로 변환하여 실제 DB 식별자로 사용한다.
        // 문자열 정렬이 아닌 숫자 정렬을 적용하여 모든 좌석 잠금 순서를 통일한다.
        List<Long> sessionSeatIds = request.getSessionSeatIds().stream()
                .map(Long::valueOf).sorted().toList();

        // 동일 좌석 ID가 요청에 중복 포함된 경우 잘못된 요청으로 처리한다.
        if (sessionSeatIds.stream().distinct().count() != sessionSeatIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "중복된 좌석이 포함되어 있습니다.");
        }

        // 3. 멱등성 키를 이용한 기존 예매 주문 확인
        // reservation.member_id와 idempotency_key가 일치하는 주문을 조회한다.
        // 회원 잠금을 획득한 상태이므로 동일 회원의 중복 요청이 동시에 주문을 생성할 수 없다.
        // Repository의 멱등성 조회 메서드에서 기존 주문의 비관적 잠금을 직접 획득한다.
        Reservation existingReservation = reservationRepository
                .findByMemberIdAndIdempotencyKey(member.getMemberId(), request.getIdempotencyKey())
                .orElse(null);

        if (existingReservation != null) {

            List<ReservationItem> existingItems = reservationItemRepository
                    .findByReservationIdOrderBySessionSeatIdAsc(existingReservation.getReservationId());

            List<Long> existingSeatIds = existingItems.stream()
                    .map(ReservationItem::getSessionSeatId).toList();

            // 동일 멱등성 키는 동일 회차와 동일 좌석 목록에 대해서만 재사용할 수 있다.
            // 다른 요청에 기존 키를 재사용하는 경우 HTTP 409를 반환한다.
            if (!existingReservation.getSessionId().equals(sessionId)
                    || !existingSeatIds.equals(sessionSeatIds)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "동일한 멱등성 키에 다른 예매 요청을 사용할 수 없습니다.");
            }

            // 기존 주문을 반환하며 신규 주문 생성이나 선점 시간 연장은 수행하지 않는다.
            return toReservationDTO(existingReservation, existingItems);
        }

        // 4. 회차별 판매 좌석의 비관적 잠금 획득
        // session_seat.session_seat_id를 숫자 PK 오름차순으로 조회한다.
        // 여러 회원이 동일 좌석을 요청하는 경우 먼저 잠금을 획득한 트랜잭션만 상태를 변경할 수 있다.
        // 잠금은 선점 트랜잭션이 종료될 때까지 유지되며 결제 대기 시간 동안 유지하지 않는다.
        List<SessionSeat> lockedSeats = new ArrayList<>();

        for (Long sessionSeatId : sessionSeatIds) {
            SessionSeat sessionSeat = sessionSeatRepository.findBySessionSeatId(sessionSeatId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "판매 좌석을 찾을 수 없습니다."));

            // 요청 좌석이 URL에서 지정한 공연 회차에 속하는지 검증한다.
            if (!sessionId.equals(sessionSeat.getSessionId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "선택한 좌석이 해당 공연 회차에 속하지 않습니다.");
            }

            // 잠금 획득 이후 최신 좌석 상태를 확인한다.
            // HELD, SOLD, BLOCKED 상태의 좌석은 선점할 수 없다.
            if (!"AVAILABLE".equals(sessionSeat.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 선점되었거나 예매할 수 없는 좌석입니다.");
            }

            lockedSeats.add(sessionSeat);
        }

        // 5. 공연 공개 여부 및 회차별 예매 가능 기간 검증
        PerformanceSession session = performanceService.findNonDraftSession(sessionId);
        Performance performance = performanceService.findPublishedPerformance(session.getPerformanceId());

        // 잠금 대기 중 예매 마감 시각이 지날 수 있으므로 잠금 획득 이후 서버 시각을 확인한다.
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // performance_session.status, booking_opens_at, booking_closes_at을 검증한다.
        if (!"OPEN".equals(session.getStatus())
                || now.isBefore(session.getBookingOpensAt())
                || !now.isBefore(session.getBookingClosesAt())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "현재 예매할 수 없는 공연 회차입니다.");
        }

        // 6. 회원별 회차 누적 예매 한도 검증
        // 기존 선점 및 확정 예매 수량에 신규 요청 수량을 합산한다.
        // 회원 잠금을 유지한 상태에서 집계하므로 동일 회원의 동시 선점에 따른 한도 초과를 방지한다.
        validateBookingLimit(member.getMemberId(), session, lockedSeats.size());

        // 7. 해당 공연에 적용되는 유효 취소 정책 조회
        // cancellation_policy.performance_id가 해당 공연과 일치해야 한다.
        // ACTIVE 상태이면서 effective_from이 현재 UTC 시각 이하인 최신 정책을 사용한다.
        CancellationPolicy cancellationPolicy = cancellationPolicyRepository
                .findFirstByPerformanceIdAndStatusAndEffectiveFromLessThanEqualOrderByPolicyVersionDesc(
                        performance.getPerformanceId(), "ACTIVE", now)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "적용 가능한 취소 정책이 없습니다."));

        // 8. 회차별 좌석 등급에 해당하는 판매가격 조회
        // session_price.session_id를 기준으로 조회하고 grade_id를 Map의 키로 사용한다.
        // 프론트엔드에서 전달한 가격이 아닌 DB의 base_amount를 예매 가격으로 사용한다.
        Map<Long, SessionPrice> prices = sessionPriceRepository.findBySessionIdOrderByGradeIdAsc(sessionId)
                .stream().collect(Collectors.toMap(SessionPrice::getGradeId, price -> price));

        // 물리적 좌석, 좌석 등급, 판매가격 및 기존 유효 예매 상세의 존재 여부를 검증한다.
        for (SessionSeat sessionSeat : lockedSeats) {
            validateSeatForHold(sessionSeat, performance, prices.get(sessionSeat.getGradeId()));
        }

        // 9. 선점 만료 시각 계산
        // 검증 처리 중 예매 마감 시각이 지났는지 다시 확인한다.
        now = LocalDateTime.now(ZoneOffset.UTC);

        if (!now.isBefore(session.getBookingClosesAt())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "예매 가능 시간이 종료되었습니다.");
        }

        LocalDateTime holdExpiresAt = now.plusMinutes(HOLD_MINUTES);

        // 선점 만료 시각이 회차의 예매 마감 시각을 초과하지 않도록 제한한다.
        if (holdExpiresAt.isAfter(session.getBookingClosesAt())) {
            holdExpiresAt = session.getBookingClosesAt();
        }

        // 10. PENDING 상태의 예매 주문 생성
        // reservation 테이블에 회원, 회차, 취소 정책, 선점 만료 시각 및 멱등성 키를 저장한다.
        // UUID를 이용하여 고유 예매 번호를 생성하며 최종 중복 방지는 DB UNIQUE 제약으로 보장한다.
        Reservation reservation = new Reservation();
        reservation.setReservationNo("R-" + UUID.randomUUID().toString().replace("-", ""));
        reservation.setMemberId(member.getMemberId());
        reservation.setSessionId(sessionId);
        reservation.setCancelPolicyId(cancellationPolicy.getPolicyId());
        reservation.setStatus("PENDING");
        reservation.setHoldExpiresAt(holdExpiresAt);
        reservation.setConfirmedAt(null);
        reservation.setCreatedAt(now);
        reservation.setUpdatedAt(now);
        reservation.setIdempotencyKey(request.getIdempotencyKey());

        reservation = reservationRepository.save(reservation);

        // 11. PENDING 상태의 예매 상세 생성
        // reservation_item에 예매 주문 ID, 판매 좌석 ID 및 서버에서 확인한 기본 판매가격을 저장한다.
        // 할인금액과 예매 수수료는 선점 단계에서 0원으로 초기화한다.
        List<ReservationItem> reservationItems = new ArrayList<>();

        for (SessionSeat sessionSeat : lockedSeats) {
            SessionPrice price = prices.get(sessionSeat.getGradeId());

            ReservationItem item = new ReservationItem();
            item.setReservationId(reservation.getReservationId());
            item.setSessionSeatId(sessionSeat.getSessionSeatId());
            item.setDiscountId(null);
            item.setFaceAmount(price.getBaseAmount());
            item.setDiscountAmount(0L);
            item.setBookingFeeAmount(0L);
            item.setStatus("PENDING");
            item.setCreatedAt(now);
            item.setUpdatedAt(now);

            reservationItems.add(item);

            // 12. 회차별 판매 좌석 상태 변경
            // 비관적 잠금을 획득한 AVAILABLE 좌석만 HELD 상태로 변경한다.
            // 영속 상태의 Entity이므로 트랜잭션 종료 시 변경 감지를 통해 DB에 반영된다.
            sessionSeat.setStatus("HELD");
            sessionSeat.setUpdatedAt(now);
        }

        // 예매 상세를 저장하고 DB 제약조건 위반 여부를 확인한다.
        // 제약조건 위반 시 예외가 발생하며 주문, 상세 및 좌석 상태 변경 전체가 롤백된다.
        reservationItems = reservationItemRepository.saveAllAndFlush(reservationItems);

        // 생성된 예매 주문 및 좌석별 상세 정보를 반환한다.
        return toReservationDTO(reservation, reservationItems);
    }


    // ==================================================
    // 2-1. 회원별 예매 주문 조회 및 결제 준비
    // ==================================================

    // member, reservation, reservation_item 테이블에서 본인의 전체 예매 내역을 조회한다.
    // 취소 및 만료 주문도 포함하며 최신 주문부터 반환한다.
    public List<ReservationDTO> selectReservationList(Principal principal) {
        Member member = findReservationMember(principal);
        List<Reservation> reservations = reservationRepository
                .findByMemberIdOrderByCreatedAtDescReservationIdDesc(member.getMemberId());
        return reservations.stream()
                .map(reservation -> toReservationDTO(reservation,
                        reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(reservation.getReservationId())))
                .toList();
    }

    // reservation_id와 member_id를 함께 검증하여 본인의 주문 및 상세만 반환한다.
    public ReservationDTO selectReservation(Long reservationId, Principal principal) {
        Member member = findReservationMember(principal);
        Reservation reservation = reservationRepository
                .findByReservationIdAndMemberId(reservationId, member.getMemberId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다."));
        List<ReservationItem> reservationItems = reservationItemRepository
                .findByReservationIdOrderBySessionSeatIdAsc(reservationId);
        return toReservationDTO(reservation, reservationItems);
    }

    // 기존 PENDING 주문의 결제 가능 여부를 조회한다.
    // reservation, reservation_item, session_seat의 상태 및 선점 소유 관계를 확인한다.
    // 신규 주문 생성이나 상태 변경은 수행하지 않는다.
    public ReservationDTO selectCheckout(Long reservationId, Principal principal) {
        Member member = findReservationMember(principal);
        Reservation reservation = reservationRepository
                .findByReservationIdAndMemberId(reservationId, member.getMemberId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다."));

        if (!"PENDING".equals(reservation.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 가능한 예매 주문이 아닙니다.");
        }

        // 스케줄러 실행 이전이라도 선점 시간이 종료된 주문은 차단한다.
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (!reservation.getHoldExpiresAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "좌석 선점 시간이 만료되었습니다.");
        }

        List<ReservationItem> reservationItems = reservationItemRepository
                .findByReservationIdOrderBySessionSeatIdAsc(reservationId);
        if (reservationItems.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "예매 상세 정보가 없습니다.");
        }

        // 모든 예매 상세와 판매 좌석의 상태 및 소유 관계를 확인한다.
        for (ReservationItem item : reservationItems) {
            if (!"PENDING".equals(item.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 가능한 예매 상세가 아닙니다.");
            }
            SessionSeat sessionSeat = sessionSeatRepository.findById(item.getSessionSeatId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "판매 좌석 정보를 찾을 수 없습니다."));
            if (!reservation.getSessionId().equals(sessionSeat.getSessionId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "예매 주문과 좌석의 회차가 일치하지 않습니다.");
            }
            if (!"HELD".equals(sessionSeat.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "좌석 선점 상태가 유효하지 않습니다.");
            }
            ReservationItem activeItem = reservationItemRepository
                    .findBySessionSeatIdAndStatusIn(sessionSeat.getSessionSeatId(), List.of("PENDING", "VALID"))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "유효한 좌석 선점 정보가 없습니다."));
            if (!reservationId.equals(activeItem.getReservationId())
                    || !item.getReservationItemId().equals(activeItem.getReservationItemId())
                    || !"PENDING".equals(activeItem.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "좌석 선점 소유 관계가 일치하지 않습니다.");
            }
        }

        // 조회 도중 만료된 주문을 차단한다.
        if (!reservation.getHoldExpiresAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "좌석 선점 시간이 만료되었습니다.");
        }

        // 실제 결제에서는 비관적 잠금을 획득한 후 모든 조건을 다시 검증한다.
        return toReservationDTO(reservation, reservationItems);
    }

    // Principal의 로그인 ID로 member 테이블의 정상 회원을 확인한다.
    private Member findReservationMember(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        Member member = memberRepository.findByLoginId(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "회원 정보를 찾을 수 없습니다."));
        if (!"ACTIVE".equals(member.getStatus())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이용할 수 없는 회원입니다.");
        }
        return member;
    }


    // ==================================================
    // 3. 선점 만료 및 자동 복구
    // ==================================================

    // reservation 테이블의 PENDING 주문 중 hold_expires_at이 현재 UTC 시각 이하인 주문을 조회한다.
    // 조회와 주문별 상태 변경의 트랜잭션을 분리하여 이전 영속 상태의 재사용을 방지한다.
    // TransactionTemplate과 REQUIRES_NEW로 주문별 커밋 및 롤백 범위를 분리한다.
    // 특정 주문의 실패가 다른 주문의 좌석 복구에 영향을 주지 않도록 한다.
    @Scheduled(fixedDelay = 30000)
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void expireHeldReservations() {
        TransactionTemplate readTransaction = new TransactionTemplate(transactionManager);
        readTransaction.setReadOnly(true);
        readTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        List<Long> reservationIds = readTransaction.execute(status ->
                reservationRepository.findByStatusAndHoldExpiresAtLessThanEqual("PENDING", LocalDateTime.now(ZoneOffset.UTC))
                        .stream().map(Reservation::getReservationId).sorted().toList());

        if (reservationIds == null || reservationIds.isEmpty()) return;

        TransactionTemplate writeTransaction = new TransactionTemplate(transactionManager);
        writeTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        RuntimeException processingFailure = null;

        // 주문별 독립 트랜잭션을 실행하고 실패한 주문만 롤백한다.
        for (Long reservationId : reservationIds) {
            try {
                writeTransaction.executeWithoutResult(status -> expireReservation(reservationId));
            } catch (RuntimeException e) {
                if (processingFailure == null) processingFailure = new IllegalStateException("좌석 선점 만료 처리 중 오류가 발생했습니다.");
                processingFailure.addSuppressed(new IllegalStateException("만료 처리 실패 reservation_id: " + reservationId, e));
            }
        }

        // 실패한 주문은 다음 실행에서 재조회하며 오류는 Spring 기본 로그에 기록한다.
        if (processingFailure != null) throw processingFailure;
    }

    // reservation, reservation_item, session_seat 테이블의 상태를 하나의 트랜잭션에서 변경한다.
    // 주문 잠금 → 만료 조건 재검증 → 상세 조회 → 좌석 잠금 → 소유 관계 검증 → 상태 변경 순서로 처리한다.
    // 사용 기능: expireHeldReservations()의 주문별 TransactionTemplate 내부에서 호출한다.
    private void expireReservation(Long reservationId) {
        // reservation_id 기준 비관적 잠금을 획득하여 결제와 만료 처리의 충돌을 방지한다.
        Reservation reservation = reservationRepository.findByReservationId(reservationId).orElse(null);
        if (reservation == null) return;

        // 잠금 획득 이후 주문 상태와 만료 시각을 다시 확인한다.
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (!"PENDING".equals(reservation.getStatus()) || reservation.getHoldExpiresAt().isAfter(now)) return;

        // reservation 잠금 이후 payment.reservation_id와 status로 유효 결제를 잠근다.
        // PaymentService의 승인 사전 검증과 동일한 reservation → payment → session_seat 순서를 유지한다.
        Payment payment = paymentRepository.findByReservationIdAndStatusIn(reservationId, List.of("PENDING", "APPROVED")).orElse(null);

        // 승인 완료 또는 payment.provider_transaction_id가 기록된 승인 진행 건은 좌석을 해제하지 않는다.
        // 외부 승인 결과가 미확정인 경우 PaymentService의 결제 복구 처리에 맡긴다.
        if (payment != null && ("APPROVED".equals(payment.getStatus()) || payment.getProviderTransactionId() != null)) return;

        // reservation_id 기준 상세 조회 및 session_seat_id 숫자 오름차순 잠금 순서 유지
        List<ReservationItem> reservationItems = reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(reservationId);
        if (reservationItems.isEmpty()) throw new IllegalStateException("만료 대상 예매 주문의 상세 정보가 없습니다.");

        List<SessionSeat> lockedSeats = new ArrayList<>();
        for (ReservationItem item : reservationItems) {
            if (!"PENDING".equals(item.getStatus())) throw new IllegalStateException("만료 대상 예매 상세의 상태가 올바르지 않습니다.");

            SessionSeat sessionSeat = sessionSeatRepository.findBySessionSeatId(item.getSessionSeatId())
                    .orElseThrow(() -> new IllegalStateException("만료 대상 판매 좌석을 찾을 수 없습니다."));

            // 주문과 좌석의 회차 및 현재 선점 상태를 확인한다.
            if (!reservation.getSessionId().equals(sessionSeat.getSessionId())) throw new IllegalStateException("예매 주문과 판매 좌석의 회차가 일치하지 않습니다.");
            if (!"HELD".equals(sessionSeat.getStatus())) throw new IllegalStateException("만료 대상 판매 좌석의 상태가 올바르지 않습니다.");

            // 현재 유효한 예매 상세의 주문 ID와 상세 ID를 확인하여 다른 주문의 좌석 복구를 방지한다.
            ReservationItem activeItem = reservationItemRepository.findBySessionSeatIdAndStatusIn(sessionSeat.getSessionSeatId(), List.of("PENDING", "VALID"))
                    .orElseThrow(() -> new IllegalStateException("판매 좌석의 유효한 예매 상세가 없습니다."));
            if (!reservationId.equals(activeItem.getReservationId())
                    || !item.getReservationItemId().equals(activeItem.getReservationItemId())
                    || !"PENDING".equals(activeItem.getStatus())) {
                throw new IllegalStateException("판매 좌석의 선점 소유 관계가 일치하지 않습니다.");
            }
            lockedSeats.add(sessionSeat);
        }

        // 모든 검증이 완료된 후 주문, 상세, 좌석의 상태를 변경한다.
        now = LocalDateTime.now(ZoneOffset.UTC);
        for (ReservationItem item : reservationItems) {
            item.setStatus("EXPIRED");
            item.setUpdatedAt(now);
        }
        reservation.setStatus("EXPIRED");
        reservation.setUpdatedAt(now);
        for (SessionSeat sessionSeat : lockedSeats) {
            sessionSeat.setStatus("AVAILABLE");
            sessionSeat.setUpdatedAt(now);
        }

        // 승인 시작 전의 payment(PENDING, provider_transaction_id NULL)도 함께 종료한다.
        // payment_history에 실패 이력을 추가하여 예매 만료와 결제 종료를 동일 트랜잭션으로 처리한다.
        if (payment != null) {
            payment.setStatus("FAILED");
            payment.setFailureCode("HOLD_EXPIRED");
            payment.setUpdatedAt(now);

            PaymentHistory history = new PaymentHistory();
            history.setPaymentId(payment.getPaymentId());
            history.setEventType("FAILED");
            history.setFromStatus("PENDING");
            history.setToStatus("FAILED");
            history.setResultCode("HOLD_EXPIRED");
            history.setProviderEventRef(null);
            history.setOccurredAt(now);
            paymentHistoryRepository.save(history);
        }

        // 영속 Entity의 변경 감지를 이용하며 DB 제약 위반 시 주문별 트랜잭션 전체를 롤백한다.
        reservationItemRepository.flush();
    }


    // ==================================================
    // 4. 회원별 예매 한도 및 좌석 선점 조건 검증
    // ==================================================

    // 회원별 회차 누적 예매 수량 검증
    // 사용 기능: holdSeats()
    // reservation 테이블에서 회원 ID, 회차 ID 및 유효 주문 상태를 기준으로 주문을 조회한다.
    // reservation_item 테이블에서 PENDING 및 VALID 상태의 상세 수량을 집계한다.
    // performance_session.max_tickets_per_member를 초과하는 신규 선점을 제한한다.
    private void validateBookingLimit(Long memberId, PerformanceSession session, int requestedCount) {

        List<Reservation> reservations = reservationRepository.findByMemberIdAndSessionIdAndStatusIn(
                memberId, session.getSessionId(),
                List.of("PENDING", "CONFIRMED", "PARTIALLY_CANCELLED"));

        List<Long> reservationIds = reservations.stream()
                .map(Reservation::getReservationId).toList();

        // 기존 예매 주문이 없는 경우 집계 쿼리를 실행하지 않는다.
        long existingCount = reservationIds.isEmpty() ? 0L
                : reservationItemRepository.countByReservationIdInAndStatusIn(
                reservationIds, List.of("PENDING", "VALID"));

        // 기존 선점 및 확정 좌석과 신규 요청 좌석의 합계가 예매 한도를 초과하는지 확인한다.
        if (existingCount + requestedCount > session.getMaxTicketsPerMember()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "회원별 회차 예매 가능 수량을 초과하였습니다.");
        }
    }

    // 회차별 판매 좌석의 실제 선점 가능 여부 검증
    // 사용 기능: holdSeats()
    // seat, seat_grade, session_price 및 reservation_item 테이블을 이용한다.
    // FK만으로 보장되지 않는 공연장, 공연별 등급 및 판매 상태의 일치 여부를 확인한다.
    // 반드시 session_seat의 비관적 잠금을 획득한 이후 호출한다.
    private void validateSeatForHold(SessionSeat sessionSeat, Performance performance, SessionPrice price) {

        Seat seat = seatRepository.findById(sessionSeat.getSeatId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "물리적 좌석 정보가 없습니다."));

        SeatGrade grade = seatGradeRepository.findById(sessionSeat.getGradeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "좌석 등급 정보가 없습니다."));

        // 공연장, 공연별 좌석 등급 및 회차별 판매가격의 참조 관계를 검증한다.
        if (!performance.getVenueId().equals(seat.getVenueId())
                || !performance.getPerformanceId().equals(grade.getPerformanceId())
                || price == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "회차별 좌석 정보가 올바르지 않습니다.");
        }

        // 물리적 좌석과 좌석 등급이 모두 ACTIVE 상태인 경우에만 선점할 수 있다.
        if (!"ACTIVE".equals(seat.getStatus()) || !"ACTIVE".equals(grade.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "현재 판매할 수 없는 좌석입니다.");
        }

        // AVAILABLE 좌석에 PENDING 또는 VALID 상태의 예매 상세가 존재하는지 확인한다.
        // 좌석 상태와 예매 상세의 상태가 불일치하는 경우 신규 선점을 제한한다.
        // DB의 조건부 UNIQUE 인덱스와 함께 중복 예매 상세 등록을 방지한다.
        if (reservationItemRepository.findBySessionSeatIdAndStatusIn(
                sessionSeat.getSessionSeatId(), List.of("PENDING", "VALID")).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "해당 좌석에 유효한 예매 정보가 존재합니다.");
        }
    }


    // ==================================================
    // 5. 회차별 판매 좌석 Entity → DTO 변환
    // ==================================================

    // 회차별 판매 좌석 Entity → DTO 변환
    // session_seat, seat, seat_grade, session_price 테이블에서 조회한 데이터를 하나의 DTO로 구성한다.
    // 좌석 위치, 좌석 등급, 판매가격, 판매 상태 및 예매 가능 여부를 함께 전달한다.
    // 사용 기능: 회차별 판매 좌석 조회
    private SessionSeatDTO toDTO(SessionSeat sessionSeat, Seat seat, SeatGrade grade,
                                 SessionPrice price, boolean bookable) {
        SessionSeatDTO dto = new SessionSeatDTO();

        // 회차별 판매 좌석 식별정보
        dto.setSessionSeatId(sessionSeat.getSessionSeatId().toString());
        dto.setSessionId(sessionSeat.getSessionId().toString());
        dto.setSeatId(sessionSeat.getSeatId().toString());
        dto.setGradeId(sessionSeat.getGradeId().toString());

        // 물리적 좌석 위치 정보
        dto.setFloorLabel(seat.getFloorLabel());
        dto.setSectionName(seat.getSectionName());
        dto.setRowLabel(seat.getRowLabel());
        dto.setSeatNumber(seat.getSeatNumber());

        // 좌석 등급 및 기본 판매가격
        dto.setGradeName(grade.getGradeName());
        dto.setBaseAmount(price.getBaseAmount());

        // 회차별 좌석 판매 상태 및 서버에서 계산한 예매 가능 여부
        dto.setStatus(sessionSeat.getStatus());
        dto.setBookable(bookable);

        return dto;
    }


    // ==================================================
    // 6. 예매 주문 및 상세 Entity → DTO 변환
    // ==================================================

    // 예매 주문 Entity → DTO 변환
    // reservation 테이블의 주문 정보와 reservation_item 테이블의 상세 정보를 결합한다.
    // 사용 기능: 좌석 선점 결과 반환 및 멱등성 요청에 대한 기존 주문 반환
    private ReservationDTO toReservationDTO(Reservation reservation, List<ReservationItem> items) {

        ReservationDTO dto = new ReservationDTO();

        // DB 식별자는 JavaScript 정수 정밀도 손실 방지를 위해 문자열로 전달한다.
        dto.setReservationId(reservation.getReservationId().toString());
        dto.setReservationNo(reservation.getReservationNo());
        dto.setMemberId(reservation.getMemberId().toString());
        dto.setSessionId(reservation.getSessionId().toString());
        dto.setCancelPolicyId(reservation.getCancelPolicyId().toString());

        // 예매 주문 상태 및 선점 만료 시각
        dto.setStatus(reservation.getStatus());
        dto.setHoldExpiresAt(reservation.getHoldExpiresAt());
        dto.setConfirmedAt(reservation.getConfirmedAt());
        dto.setCreatedAt(reservation.getCreatedAt());
        dto.setUpdatedAt(reservation.getUpdatedAt());
        dto.setIdempotencyKey(reservation.getIdempotencyKey());

        // 해당 주문에 포함된 좌석별 예매 상세 정보
        dto.setItems(items.stream().map(this::toReservationItemDTO).toList());

        return dto;
    }

    // 예매 상세 Entity → DTO 변환
    // reservation_item 테이블의 개별 좌석, 판매가격, 할인금액, 예매 수수료 및 상태를 전달한다.
    // 사용 기능: 예매 주문 DTO 구성
    private ReservationItemDTO toReservationItemDTO(ReservationItem item) {

        ReservationItemDTO dto = new ReservationItemDTO();

        // 예매 상세 및 회차별 판매 좌석 식별정보
        dto.setReservationItemId(item.getReservationItemId().toString());
        dto.setReservationId(item.getReservationId().toString());
        dto.setSessionSeatId(item.getSessionSeatId().toString());

        // 할인 정책을 적용하지 않은 경우 discountId는 null로 반환한다.
        dto.setDiscountId(item.getDiscountId() == null ? null : item.getDiscountId().toString());

        // 서버에서 확정한 예매 상세 금액
        dto.setFaceAmount(item.getFaceAmount());
        dto.setDiscountAmount(item.getDiscountAmount());
        dto.setBookingFeeAmount(item.getBookingFeeAmount());

        // 개별 좌석의 예매 상태 및 생성·수정 시각
        dto.setStatus(item.getStatus());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        return dto;
    }
}
