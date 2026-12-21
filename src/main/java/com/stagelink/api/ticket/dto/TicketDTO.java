package com.stagelink.api.ticket.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TicketDTO {

    // ticket 테이블 기본 정보
    private String ticketId;
    private String ticketNo;
    private String reservationItemId;
    private String ownerMemberId;
    private boolean transferred;
    // 현재 소유자가 양도 주문에서 부담한 금액이다. 원예매 금액과 구분한다.
    private String transferOrderId;
    private Long transferAmount;
    private Long transferFeeAmount;
    private String status;
    private LocalDateTime issuedAt;
    private LocalDateTime usedAt;
    private LocalDateTime updatedAt;

    // reservation 및 reservation_item 예매 정보
    private String reservationId;
    private String reservationNo;
    private String sessionSeatId;

    // performance 및 performance_session 공연·회차 정보
    private String performanceId;
    private String performanceTitle;
    private String posterPath;
    private String sessionId;
    private LocalDateTime startsAt;

    // venue 공연장 정보
    private String venueId;
    private String venueName;

    // seat 및 grade 좌석 정보
    private String seatId;
    private String seatLabel;
    private String gradeName;

    // 예매 상세 금액 정보
    private Long faceAmount;
    private Long discountAmount;
    private boolean proofRequired;
    private Long bookingFeeAmount;
}
