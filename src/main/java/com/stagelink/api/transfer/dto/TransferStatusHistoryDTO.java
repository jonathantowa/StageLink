package com.stagelink.api.transfer.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 양도 매물 및 양도 주문의 상태 변경 이력을 전달하는 DTO.
// 상태 변경 이전과 이후의 값, 변경 원인 및 발생 시각을 제공한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferStatusHistoryDTO {

    // 상태 변경 이력 식별자
    private String historyId;

    // 매물 ID와 주문 ID 중 하나만 존재한다.
    private String listingId;
    private String transferOrderId;

    // 변경 이전 및 이후 상태
    private String fromStatus;
    private String toStatus;

    // 상태 변경 사유
    private String reasonCode;

    // 처리 회원 ID
    // 서버 자동 처리인 경우 NULL
    private String actorId;

    // 상태 변경 발생 시각
    private Instant occurredAt;
}