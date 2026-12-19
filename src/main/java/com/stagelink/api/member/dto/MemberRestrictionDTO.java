package com.stagelink.api.member.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 회원 제재 조회 결과를 전달한다.
// 식별자는 문자열로, 일시는 UTC 기준으로 전달한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberRestrictionDTO {

    private String restrictionId;
    private String memberId;
    private String restrictedBy;
    // BOOKING: 예매, TRANSFER: 양도, ALL: 전체
    private String restrictionType;
    private String reason;
    private Instant startsAt;
    private Instant endsAt;
    private String releasedBy;
    private Instant releasedAt;
    private String releaseReason;
    private Instant createdAt;
    private Instant updatedAt;
}
