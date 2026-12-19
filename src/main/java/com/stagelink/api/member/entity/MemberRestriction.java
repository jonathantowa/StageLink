package com.stagelink.api.member.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// member_restriction 테이블의 회원 제재 정보를 관리한다.
@Entity
@Table(name = "member_restriction")
@Getter
@Setter
@NoArgsConstructor
public class MemberRestriction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "restriction_id")
    private Long restrictionId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    // 제재를 등록한 관리자 ID
    @Column(name = "restricted_by", nullable = false)
    private Long restrictedBy;

    // BOOKING: 예매, TRANSFER: 양도, ALL: 전체
    @Column(name = "restriction_type", nullable = false, length = 30)
    private String restrictionType;

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    // 종료 시각을 정하지 않은 제재는 NULL을 저장한다.
    @Column(name = "ends_at")
    private LocalDateTime endsAt;

    // 제재를 해제한 관리자 ID. 해제 시각 및 사유와 함께 저장한다.
    @Column(name = "released_by")
    private Long releasedBy;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @Column(name = "release_reason", length = 500)
    private String releaseReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
