package com.stagelink.api.payment.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// settlement 테이블의 판매자 정산 정보를 전달한다.
//
// 양도 거래 완료 이후 생성된 정산금액과
// 정산 상태 및 지급 가능 시각을 반환할 때 사용한다.
//
// DB의 숫자형 식별자는 문자열로 반환하며,
// 시간 정보는 UTC 기준 Instant로 전달한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SettlementDTO {

    // 판매자 정산 정보 ID
    private String settlementId;

    // 정산의 근거가 되는 양도 주문 ID
    private String transferOrderId;

    // 판매자 최종 정산금액
    private Long netAmount;

    // 정산 처리 상태
    private String status;

    // 정산 가능 시각
    private Instant payableAt;

    // 정산 보류 사유
    private String holdReason;

    // 실제 정산 지급 완료 시각
    private Instant paidAt;

    // 정산 정보 생성 시각
    private Instant createdAt;

    // 정산 정보 최종 변경 시각
    private Instant updatedAt;
}