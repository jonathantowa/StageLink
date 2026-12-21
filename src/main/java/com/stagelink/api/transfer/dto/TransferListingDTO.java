package com.stagelink.api.transfer.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 공개 및 지정 양도 매물 정보를 전달하는 DTO.
// 매물의 가격, 거래 상태 및 양도 가능 기간을 제공한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferListingDTO {

    // 양도 매물 식별자
    private String listingId;

    // 지정 양도 등록 시 함께 생성된 수락 대기 주문 식별자
    // 공개 양도 등록 시에는 NULL을 반환한다.
    private String transferOrderId;

    // 양도 대상 티켓 및 판매자 식별자
    private String ticketId;
    private String sellerId;

    // 양도 등록 당시 적용된 정책
    private String policyId;

    // PUBLIC: 공개 양도, DESIGNATED: 지정 양도
    private String matchingType;

    // 지정 양도 대상 회원
    private String designatedMemberId;

    // 양도 가능 최대 판매금액
    private Long priceCapAmount;

    // 판매자가 등록한 양도 판매금액
    private Long askingPrice;

    // 양도 매물 상태
    private String status;

    // 판매자가 설정한 양도 마감 시각
    private Instant expiresAt;

    private Instant createdAt;
    private Instant updatedAt;

    // ==================================================
    // 양도 매물 화면 표시용 추가 조회 정보
    // ==================================================

    // 공연 및 회차 정보
    private String performanceId;
    private String performanceTitle;
    private String posterPath;
    private String categoryName;
    private String regionCode;
    private String castDescription;
    private Long faceAmount;
    private String sessionId;
    private Instant startsAt;

    // 공연장 및 좌석 표시 정보
    private String venueName;
    private String gradeName;
    private String seatLabel;

    // 구매자 수수료 및 최종 결제 예정 금액
    private Long buyerFeeAmount;
    private Long totalAmount;
}