package com.stagelink.api.member.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// organizer 테이블의 주최자 정보를 관리한다.
@Entity
@Table(name = "organizer")
@Getter
@Setter
@NoArgsConstructor
public class Organizer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "organizer_id")
    private Long organizerId;

    // 활성 주최자는 반드시 회원 계정과 연결한다.
    @Column(name = "member_id")
    private Long memberId;

    // 구분 기호를 제외한 사업자등록번호 10자리
    @Column(name = "business_number", nullable = false, length = 10)
    private String businessNumber;

    @Column(name = "organizer_name", nullable = false, length = 100)
    private String organizerName;

    @Column(name = "contact_phone", nullable = false, length = 20)
    private String contactPhone;

    @Column(name = "contact_email", nullable = false, length = 254)
    private String contactEmail;

    // PENDING: 대기, ACTIVE: 활성, INACTIVE: 비활성
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
