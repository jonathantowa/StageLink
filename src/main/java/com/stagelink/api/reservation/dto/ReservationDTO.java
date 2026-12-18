package com.stagelink.api.reservation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

// 예매 주문 및 좌석 선점 결과를 전달한다.
// reservation 테이블의 주문 정보와 reservation_item 테이블의 좌석별 상세 정보를 포함한다.
// 연동 대상 화면: 예매 좌석 선택, 결제 대기 및 예매 상세 페이지
@Getter
@Setter
@NoArgsConstructor
public class ReservationDTO {

    // JavaScript의 정수 정밀도 손실을 방지하기 위해 DB 식별자를 문자열로 전달한다.
    private String reservationId;
    private String reservationNo;
    private String memberId;
    private String sessionId;
    private String cancelPolicyId;

    // 현재 예매 주문 상태
    private String status;

    // 좌석 선점 만료 시각
    // 결제 대기 화면에서 남은 선점 시간을 표시하는 데 사용한다.
    // 실제 선점 만료 여부는 서버에서 최종 판단한다.
    private LocalDateTime holdExpiresAt;

    private LocalDateTime confirmedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 동일 예매 요청을 식별하는 멱등성 키
    private String idempotencyKey;

    // 해당 예매 주문에 포함된 좌석별 가격, 할인금액 및 예매 상태
    private List<ReservationItemDTO> items;

    // 결제 준비 화면에 표시할 결제수단 목록
    // EASY_PAY는 간편결제 지원 여부를 나타내는 화면 표시용 코드이며 실제 요청에는 CARD를 사용한다.
    private List<String> availablePaymentMethods = List.of(
            "CARD", "EASY_PAY", "ACCOUNT_TRANSFER", "MOBILE",
            "CULTURE_GIFT_CERTIFICATE", "BOOK_GIFT_CERTIFICATE", "GAME_GIFT_CERTIFICATE");
}