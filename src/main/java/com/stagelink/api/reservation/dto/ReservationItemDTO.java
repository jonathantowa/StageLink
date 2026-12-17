package com.stagelink.api.reservation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// reservation_item 테이블의 좌석별 예매 상세 정보를 전달한다.
// 예매 주문에 포함된 개별 좌석의 가격, 할인금액, 수수료 및 상태를 제공한다.
// 연동 대상 화면: 결제 대기, 예매 상세 및 취소 금액 안내 페이지
@Getter
@Setter
@NoArgsConstructor
public class ReservationItemDTO {

    // DB 식별자는 문자열로 전달한다.
    private String reservationItemId;
    private String reservationId;
    private String sessionSeatId;
    private String discountId;

    // 서버에서 확정한 좌석 판매가격, 할인금액 및 예매 수수료
    // 프론트엔드에서 계산한 금액을 예매 및 결제의 기준으로 사용하지 않는다.
    private Long faceAmount;
    private Long discountAmount;
    private Long bookingFeeAmount;

    // 개별 좌석의 예매 상세 상태
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}