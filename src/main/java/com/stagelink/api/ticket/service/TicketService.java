package com.stagelink.api.ticket.service;

import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.performance.entity.Performance;
import com.stagelink.api.performance.entity.PerformanceSession;
import com.stagelink.api.performance.entity.Seat;
import com.stagelink.api.performance.entity.SeatGrade;
import com.stagelink.api.performance.entity.Venue;
import com.stagelink.api.performance.repository.PerformanceRepository;
import com.stagelink.api.performance.repository.PerformanceSessionRepository;
import com.stagelink.api.performance.repository.SeatRepository;
import com.stagelink.api.performance.repository.SeatGradeRepository;
import com.stagelink.api.performance.repository.VenueRepository;
import com.stagelink.api.reservation.entity.Reservation;
import com.stagelink.api.reservation.entity.ReservationItem;
import com.stagelink.api.reservation.entity.SessionSeat;
import com.stagelink.api.reservation.repository.ReservationRepository;
import com.stagelink.api.reservation.repository.ReservationItemRepository;
import com.stagelink.api.reservation.repository.SessionSeatRepository;
import com.stagelink.api.ticket.dto.TicketDTO;
import com.stagelink.api.ticket.entity.Ticket;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.transfer.repository.TicketTransferHistoryRepository;
import com.stagelink.api.transfer.repository.TransferOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketService {

    private final com.stagelink.api.performance.service.DiscountService discounts;

    private final TicketRepository ticketRepository;
    private final TicketTransferHistoryRepository transferHistory;
    private final TransferOrderRepository transferOrders;
    private final MemberRepository memberRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationItemRepository reservationItemRepository;
    private final SessionSeatRepository sessionSeatRepository;
    private final PerformanceSessionRepository performanceSessionRepository;
    private final PerformanceRepository performanceRepository;
    private final VenueRepository venueRepository;
    private final SeatRepository seatRepository;
    private final SeatGradeRepository seatGradeRepository;

    // 모바일 티켓 발급 시 입장 인증 권한을 함께 발급한다.
    // 기존 결제 승인 트랜잭션(TX3)에 참여하여 처리한다.
    private final TicketAccessCodeService ticketAccessCodeService;


    // PaymentService의 승인 결과 반영 트랜잭션(TX3)에 참여한다.
// 정상 결제 승인 및 결제 승인 복구 과정에서 호출한다.
//
// reservation_item 테이블의 유효한 예매 상세 1건마다
// ticket 테이블에 모바일 티켓 1건을 발급한다.
//
// 신규 티켓마다 ticket_access_code 테이블에
// 최초 입장 인증 권한을 함께 발급한다.
//
// 독립적인 트랜잭션으로 티켓이나 입장 인증정보를 발급하지 않는다.
// 발급 실패 시 결제 승인 결과의 내부 DB 반영도 함께 롤백한다.
    @Transactional(propagation = Propagation.MANDATORY)
    public void issueTickets(
            Reservation reservation,
            List<ReservationItem> items
    ) {

        // reservation.status가 CONFIRMED인 예매에 대해서만
        // 모바일 티켓 및 입장 인증정보를 발급한다.
        if (!"CONFIRMED".equals(reservation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "확정된 예매만 티켓을 발급할 수 있습니다."
            );
        }

        // 티켓을 발급할 예매 상세가 존재하는지 확인한다.
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "티켓을 발급할 예매 상세가 없습니다."
            );
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        List<Ticket> tickets = new ArrayList<>();

        for (ReservationItem item : items) {

            // 다른 예매의 상세 정보가 전달되거나
            // 유효하지 않은 예매 상세에 티켓이 발급되는 것을 방지한다.
            if (!reservation.getReservationId()
                    .equals(item.getReservationId())
                    || !"VALID".equals(item.getStatus())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "유효하지 않은 예매 상세입니다."
                );
            }

            // reservation_item_id UNIQUE 제약과 기존 예매 잠금을
            // 활용하여 모바일 티켓의 중복 발급을 방지한다.
            //
            // 기존 티켓이 존재하면 소유자와 상태를 변경하지 않으며
            // 기존 입장 인증정보도 임의로 재발급하지 않는다.
            if (ticketRepository
                    .findByReservationItemId(
                            item.getReservationItemId()
                    ).isPresent()) {

                continue;
            }

            // 예매 상세 1건에 대응하는 모바일 티켓을 생성한다.
            Ticket ticket = new Ticket();

            ticket.setTicketNo(
                    "T-" + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
            );

            ticket.setReservationItemId(
                    item.getReservationItemId()
            );

            // 최초 발급 시에는 예매 회원을 티켓 소유자로 설정한다.
            ticket.setOwnerMemberId(reservation.getMemberId());

            ticket.setStatus("ACTIVE");
            ticket.setIssuedAt(now);
            ticket.setUsedAt(null);
            ticket.setUpdatedAt(now);

            tickets.add(ticket);
        }

        // 다중 좌석 예매 시 예매 상세별로 생성한 티켓을
        // 동일한 결제 승인 트랜잭션에서 저장한다.
        if (!tickets.isEmpty()) {

            ticketRepository.saveAll(tickets);

            // ticket 테이블의 INSERT를 DB에 반영하고
            // 입장 인증정보 발급에 필요한 ticket_id를 확보한다.
            // flush는 트랜잭션의 COMMIT을 의미하지 않는다.
            ticketRepository.flush();

            // 신규 발급된 티켓마다 독립적인 입장 인증 권한을 발급한다.
            //
            // ticket_access_code 테이블에 code_version 1,
            // ACTIVE 상태의 입장 인증정보를 저장한다.
            //
            // TicketAccessCodeService 역시 MANDATORY 전파 속성을
            // 사용하므로 기존 결제 승인 트랜잭션에 참여한다.
            //
            // 입장 인증정보 발급에 실패하면 신규 티켓을 포함한
            // 내부 DB의 결제 승인 반영도 함께 롤백된다.
            for (Ticket ticket : tickets) {

                ticketAccessCodeService.issueInitialAccessCode(ticket);
            }
        }
    }

    // 최초 예매 회원이 아닌 ticket.owner_member_id를 기준으로 현재 보유 티켓을 조회한다.
    public List<TicketDTO> selectTickets(Principal principal) {
        Member member = findTicketMember(principal);

        return ticketRepository.findByOwnerMemberIdOrderByIssuedAtDescTicketIdDesc(member.getMemberId())
                .stream().map(this::toTicketDTO).toList();
    }

    // 티켓 ID와 현재 소유 회원 ID를 함께 검증하여 타인의 티켓 조회를 차단한다.
    public TicketDTO selectTicket(Long ticketId, Principal principal) {
        Member member = findTicketMember(principal);

        Ticket ticket = ticketRepository.findByTicketIdAndOwnerMemberId(ticketId, member.getMemberId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "티켓 정보를 찾을 수 없습니다."));

        return toTicketDTO(ticket);
    }

    // Spring Security 세션의 로그인 ID로 실제 회원 및 활성 상태를 확인한다.
    private Member findTicketMember(Principal principal) {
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

    // ticket의 reservation_item_id를 시작으로 실제 예매, 공연, 회차 및 좌석 정보를 조회한다.
    // 공연 종료, 예매 취소 또는 티켓 양도 이후에도 기존 티켓의 상세 정보를 조회할 수 있도록 상태 필터를 적용하지 않는다.
    private TicketDTO toTicketDTO(Ticket ticket) {

        ReservationItem item = reservationItemRepository.findById(ticket.getReservationItemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "티켓의 예매 상세 정보가 없습니다."));

        Reservation reservation = reservationRepository.findById(item.getReservationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "티켓의 예매 정보가 없습니다."));

        SessionSeat sessionSeat = sessionSeatRepository.findById(item.getSessionSeatId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "티켓의 회차 좌석 정보가 없습니다."));

        PerformanceSession session = performanceSessionRepository.findById(reservation.getSessionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "티켓의 공연 회차 정보가 없습니다."));

        Performance performance = performanceRepository.findById(session.getPerformanceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "티켓의 공연 정보가 없습니다."));

        Venue venue = venueRepository.findById(performance.getVenueId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "티켓의 공연장 정보가 없습니다."));

        Seat seat = seatRepository.findById(sessionSeat.getSeatId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "티켓의 좌석 정보가 없습니다."));

        SeatGrade grade = seatGradeRepository.findById(sessionSeat.getGradeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "티켓의 좌석 등급 정보가 없습니다."));

        TicketDTO dto = new TicketDTO();

        // ticket 기본 정보
        dto.setTicketId(ticket.getTicketId().toString());
        dto.setTicketNo(ticket.getTicketNo());
        dto.setOwnerMemberId(ticket.getOwnerMemberId().toString());
        // 티켓당 1회 양도이므로 원예매자와 현재 소유자가 다르면 양도받은 티켓이다.
        dto.setTransferred(!reservation.getMemberId().equals(ticket.getOwnerMemberId()));
        dto.setStatus(ticket.getStatus());
        dto.setIssuedAt(ticket.getIssuedAt());
        dto.setUsedAt(ticket.getUsedAt());
        dto.setUpdatedAt(ticket.getUpdatedAt());

        // 원예매 번호와 할인 내역은 예매자 본인에게만 제공한다.
        if (!dto.isTransferred()) {
            dto.setReservationItemId(ticket.getReservationItemId().toString());
            dto.setReservationId(reservation.getReservationId().toString());
            dto.setReservationNo(reservation.getReservationNo());
            dto.setDiscountAmount(item.getDiscountAmount());
            dto.setProofRequired(discounts.requiresProof(item));
            dto.setBookingFeeAmount(item.getBookingFeeAmount());
        }
        dto.setSessionSeatId(sessionSeat.getSessionSeatId().toString());

        // performance 및 performance_session 정보
        dto.setPerformanceId(performance.getPerformanceId().toString());
        dto.setPerformanceTitle(performance.getTitle());
        dto.setPosterPath(performance.getPosterPath());
        dto.setSessionId(session.getSessionId().toString());
        dto.setStartsAt(session.getStartsAt());

        // venue 정보
        dto.setVenueId(venue.getVenueId().toString());
        dto.setVenueName(venue.getVenueName());

        // seat 및 grade 정보
        dto.setSeatId(seat.getSeatId().toString());
        dto.setSeatLabel(createSeatLabel(seat));
        dto.setGradeName(grade.getGradeName());

        // 양수인에게는 현재 소유권을 취득한 주문의 금액만 함께 제공한다.
        if (dto.isTransferred()) {
            transferHistory.findByTicketIdOrderByOccurredAtDescEventIdDesc(ticket.getTicketId()).stream()
                    .findFirst().filter(event -> ticket.getOwnerMemberId().equals(event.getToMemberId()))
                    .flatMap(event -> transferOrders.findById(event.getTransferOrderId()))
                    .filter(order -> ticket.getOwnerMemberId().equals(order.getBuyerId())
                            && "COMPLETED".equals(order.getStatus()))
                    .ifPresent(order -> {
                        dto.setTransferOrderId(order.getTransferOrderId().toString());
                        dto.setTransferAmount(order.getSaleAmount());
                        dto.setTransferFeeAmount(order.getBuyerFeeAmount() + order.getReissueFeeAmount());
                    });
        }

        dto.setFaceAmount(item.getFaceAmount());

        return dto;
    }

    // 실제 seat 테이블에 저장된 층, 구역, 열, 좌석번호를 사용한다.
    // 자유입장 및 비지정석에 존재하지 않는 좌석 위치는 임의로 생성하지 않는다.
    private String createSeatLabel(Seat seat) {
        return Stream.of(seat.getFloorLabel(), seat.getSectionName(), seat.getRowLabel(), seat.getSeatNumber())
                .filter(Objects::nonNull)
                .filter(value -> !value.isBlank())
                .collect(Collectors.joining(" "));
    }
}
