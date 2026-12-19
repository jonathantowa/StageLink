package com.stagelink.api.transfer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// transfer_listing 테이블의 공식 티켓 양도 매물을 관리한다.
// 공개 양도와 지정 양도의 등록 정보 및 판매 상태를 저장한다.
// 판매자가 지정한 양도 마감 시각을 기준으로 자동 만료를 처리한다.
@Entity
@Table(name = "transfer_listing")
@Getter
@Setter
@NoArgsConstructor
public class TransferListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "listing_id")
    private Long listingId;

    // 양도 대상 티켓 ID
    @Column(name = "ticket_id", nullable = false)
    private Long ticketId;

    // 양도 등록 당시 티켓 소유 회원 ID
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    // 양도 등록 시 적용한 공식 양도 정책 ID
    @Column(name = "policy_id", nullable = false)
    private Long policyId;

    // PUBLIC: 공개 양도, DESIGNATED: 지정 양도
    @Column(name = "matching_type", nullable = false, length = 30)
    private String matchingType;

    // 지정 양도 대상 회원 ID
    // 공개 양도인 경우 NULL을 저장한다.
    @Column(name = "designated_member_id")
    private Long designatedMemberId;

    // 양도 등록 시 서버가 계산한 최대 허용 판매금액
    // 현재 소유자의 실제 티켓 취득금액을 기준으로 계산한다.
    @Column(name = "price_cap_amount", nullable = false)
    private Long priceCapAmount;

    // 판매자가 설정한 실제 양도 판매금액
    // 0원 이상이며 최대 허용 판매금액을 초과할 수 없다.
    @Column(name = "asking_price", nullable = false)
    private Long askingPrice;

    // OPEN: 판매 중
    // LOCKED: 거래 진행 중
    // CLOSED: 양도 종료
    // CANCELLED: 판매자 등에 의한 등록 취소
    // EXPIRED: 양도 가능 기간 만료
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // 판매자가 설정한 양도 마감 시각(UTC)
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "seller_agreed_at", nullable = false)
    private LocalDateTime sellerAgreedAt;

    @Column(name = "seller_terms_version", nullable = false, length = 30)
    private String sellerTermsVersion;
}
