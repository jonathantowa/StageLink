package com.stagelink.api.reservation.service;

import com.stagelink.api.performance.entity.*;
import com.stagelink.api.performance.repository.*;
import com.stagelink.api.performance.service.PerformanceService;
import com.stagelink.api.reservation.dto.SessionSeatDTO;
import com.stagelink.api.reservation.entity.SessionSeat;
import com.stagelink.api.reservation.repository.SessionSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

// 회차별 좌석 상태 조회 및 예매 관련 업무를 담당한다.
// 좌석 선점, 예매 등록, 선점 만료 및 예매 내역 조회는 후속 회차에서 구현한다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    private final SessionSeatRepository sessionSeatRepository;
    private final SeatRepository seatRepository;
    private final SeatGradeRepository seatGradeRepository;
    private final SessionPriceRepository sessionPriceRepository;
    private final PerformanceService performanceService;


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
    // 2. 회차별 판매 좌석 Entity → DTO 변환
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
}