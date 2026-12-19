package com.stagelink.api.member.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 주최자 조회 결과를 전달한다.
// 식별자는 문자열로, 일시는 UTC 기준으로 전달한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrganizerDTO {

    private String organizerId;
    private String memberId;
    private String businessNumber;
    private String organizerName;
    private String contactPhone;
    private String contactEmail;
    // PENDING: 대기, ACTIVE: 활성, INACTIVE: 비활성
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}
