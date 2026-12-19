package com.stagelink.api.transfer.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// ticket_transfer_history 테이블의 소유권 이전 이력을 전달한다.
//
// TransferService에서 Entity를 DTO로 변환한다.
// DB의 숫자형 식별자는 문자열로 반환하며,
// 소유권 이전 시각은 UTC 기준 Instant로 전달한다.
//
// 실제 입장 인증 토큰은 포함하지 않는다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TicketTransferHistoryDTO {

    // 티켓 소유권 이전 이력 ID
    private String eventId;

    // 소유권 이전의 근거가 되는 양도 주문 ID
    private String transferOrderId;

    // 소유권이 이전된 기존 티켓 ID
    private String ticketId;

    // 이전 티켓 소유자 ID
    private String fromMemberId;

    // 신규 티켓 소유자 ID
    private String toMemberId;

    // 폐기된 기존 입장 코드 ID
    private String oldAccessCodeId;

    // 신규 발급된 입장 코드 ID
    private String newAccessCodeId;

    // 소유권 이전 완료 시각
    private Instant occurredAt;
}