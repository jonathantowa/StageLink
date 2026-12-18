package com.stagelink.api.ticket.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// 모바일 티켓의 입장 인증정보를 관리하는 ticket_access_code 테이블과 매핑한다.
// 티켓별 입장 인증 권한의 발급 버전과 상태, 발급·폐기·사용 이력을 관리한다.
// 60초마다 변경되는 동적 QR은 별도의 레코드로 저장하지 않는다.
@Entity
@Table(name = "ticket_access_code")
@Getter
@Setter
@NoArgsConstructor
public class TicketAccessCode {

    // 입장 코드의 기본키(PK)이다.
    // DB의 IDENTITY 기능을 이용하여 자동으로 생성한다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "access_code_id")
    private Long accessCodeId;

    // 입장 인증정보가 발급된 티켓의 식별자(FK)이다.
    // ticket 테이블의 ticket_id를 참조한다.
    @Column(name = "ticket_id", nullable = false)
    private Long ticketId;

    // 티켓별 입장 인증 권한의 발급 버전이다.
    // 최초 발급 시 1을 사용하고 인증 권한 재발급 시 증가시킨다.
    // 동적 QR의 60초 갱신으로는 증가시키지 않는다.
    @Column(name = "code_version", nullable = false)
    private Integer codeVersion;

    // 입장 인증정보의 SHA-256 해시값을 저장한다.
    // SHA-256의 256비트 결과를 64자리 16진수 문자열로 저장한다.
    // QR 토큰 원문과 서버 비밀키는 저장하지 않는다.
    @Column(name = "token_hash", nullable = false,
            length = 64, unique = true)
    private String tokenHash;

    // 입장 인증정보의 현재 상태이다.
    // ACTIVE  : 사용 가능한 인증정보
    // REVOKED : 폐기된 인증정보
    // USED    : 입장에 사용된 인증정보
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // 입장 인증 권한이 최초 발급되거나 재발급된 일시이다.
    // 기존 프로젝트의 시간 관리 기준에 따라 UTC로 저장한다.
    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    // 양도 완료 또는 예매 취소 등으로 인증정보가 폐기된 일시이다.
    // ACTIVE 및 USED 상태에서는 null을 유지한다.
    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    // 현장 입장 인증에 사용된 일시이다.
    // ACTIVE 및 REVOKED 상태에서는 null을 유지한다.
    @Column(name = "used_at")
    private LocalDateTime usedAt;
}