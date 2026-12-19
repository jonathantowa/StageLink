package com.stagelink.api.transfer.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 공식 티켓 양도 주문 정보를 전달하는 DTO.
// 지정 양도 수락 대기 및 이후 양도 구매 거래 정보를 제공한다.
// 거래 당사자의 주문 조회에 사용한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferOrderDTO {

    // 양도 주문 식별자 및 주문번호
    private String transferOrderId;
    private String orderNo;

    // 양도 매물 및 구매 회원 식별자
    private String listingId;
    private String buyerId;

    // 주문 생성 당시 확정된 판매금액 및 수수료
    private Long saleAmount;
    private Long buyerFeeAmount;
    private Long sellerFeeAmount;
    private Long reissueFeeAmount;

    // 구매자 최종 결제 예정 금액
    private Long totalAmount;

    // 양도 주문 상태
    private String status;

    // 주문 만료, 지정 양도 수락 및 거래 완료 시각
    private Instant expiresAt;
    private Instant acceptedAt;
    private Instant completedAt;

    private Instant createdAt;
    private Instant updatedAt;

    private TransferListingDTO listing;
}
