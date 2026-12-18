package com.stagelink.api.ticket.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// ticket_access_code 테이블의 입장 인증정보와
// 모바일 티켓의 동적 QR 표시 데이터를 전달하는 DTO이다.
// 현재 티켓 소유자에게 입장 인증정보를 제공할 때 사용한다.
@Getter
@Setter
@NoArgsConstructor
public class TicketAccessCodeDTO {

    // 입장 인증정보의 식별자이다.
    private String accessCodeId;

    // 입장 인증정보가 발급된 티켓의 식별자이다.
    private String ticketId;

    // 티켓별 입장 인증 권한의 발급 버전이다.
    // 60초마다 QR이 갱신되더라도 발급 버전은 변경되지 않는다.
    private Integer codeVersion;

    // 입장 인증정보의 현재 상태이다.
    // ACTIVE, REVOKED, USED 상태를 관리한다.
    private String status;

    // 입장 인증 권한이 발급된 일시이다.
    // UTC를 기준으로 전달한다.
    private LocalDateTime issuedAt;

    // 입장 인증 권한이 폐기된 일시이다.
    private LocalDateTime revokedAt;

    // 입장 인증 권한이 사용된 일시이다.
    private LocalDateTime usedAt;

    // React에서 동적 QR 이미지를 생성할 때 사용하는 인증 토큰이다.
    // 서버에서 HMAC-SHA256 기반으로 생성한다.
    // DB에 원문을 저장하지 않으며 로그에도 출력하지 않는다.
    private String qrToken;

    // 현재 동적 QR 토큰의 유효기간 시작 일시이다.
    // 입장 인증 권한의 최초 발급 일시와 구분한다.
    private LocalDateTime qrValidFrom;

    // 현재 동적 QR 토큰의 만료 일시이다.
    // React에서 남은 유효시간 및 자동 갱신 처리에 사용한다.
    private LocalDateTime qrExpiresAt;

    // 동적 QR의 갱신 주기이다.
    // 초 단위로 전달하며 현재 적용 기준은 60초이다.
    private Integer qrRefreshIntervalSeconds;

    // QR 조회 응답을 생성한 서버의 현재 UTC 시각이다.
    // 클라이언트와 서버의 시간 차이를 보정할 때 사용한다.
    private LocalDateTime serverTime;
}