package com.stagelink.api.ticket.service;

import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.ticket.dto.TicketAccessCodeDTO;
import com.stagelink.api.ticket.entity.Ticket;
import com.stagelink.api.ticket.entity.TicketAccessCode;
import com.stagelink.api.ticket.repository.TicketAccessCodeRepository;
import com.stagelink.api.ticket.repository.TicketRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.Principal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;

// 모바일 티켓의 입장 인증 권한 발급 및 동적 QR 조회를 담당한다.
// ticket, ticket_access_code, member 테이블을 사용한다.
// 현장 입장 처리는 EntryService에서 현재 인증정보를 검증한 뒤 처리한다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketAccessCodeService {

    private final TicketAccessCodeRepository ticketAccessCodeRepository;
    private final TicketRepository ticketRepository;
    private final MemberRepository memberRepository;

    // application.properties에서 환경변수로 전달받은
    // Base64 형식의 서버 비밀키이다.
    @Value("${ticket.access.secret-key}")
    private String secretKey;

    // 동적 QR 갱신 주기이다.
    // 현재 프로젝트의 적용 기준은 60초이다.
    @Value("${ticket.access.refresh-interval-seconds}")
    private int refreshIntervalSeconds;

    // Base64 문자열을 디코딩한 HMAC-SHA256용 서버 비밀키이다.
    private SecretKeySpec masterKey;

    // 서버 시작 시 비밀키와 QR 갱신 설정을 검증한다.
    // 잘못된 인증 설정으로 서버가 실행되는 것을 방지한다.
    @PostConstruct
    public void initialize() {

        byte[] decodedKey;

        try {
            decodedKey = Base64.getDecoder().decode(secretKey);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "입장 인증 비밀키의 Base64 형식이 올바르지 않습니다."
            );
        }

        // 256비트(32바이트) 비밀키만 허용한다.
        if (decodedKey.length != 32) {
            throw new IllegalStateException(
                    "입장 인증 비밀키는 32바이트여야 합니다."
            );
        }

        if (refreshIntervalSeconds <= 0) {
            throw new IllegalStateException(
                    "QR 갱신 주기는 양수여야 합니다."
            );
        }

        masterKey = new SecretKeySpec(decodedKey, "HmacSHA256");
    }

    // 시드에 표시된 미발급 건만 초기화한다. 기존 인증키가 불일치해도 덮어쓰지 않는다.
    @Transactional
    public void initializeDemoCodes() {
        for (TicketAccessCode code : ticketAccessCodeRepository
                .findByStatusAndTokenHashStartingWith("ACTIVE", "H2-SEED-")) {
            if (!code.getTokenHash().equals("H2-SEED-" + code.getAccessCodeId()))
                throw new IllegalStateException("시연 티켓의 입장 인증정보를 확인해 주세요.");
            Ticket ticket = ticketRepository.findById(code.getTicketId()).orElseThrow();
            code.setTokenHash(createSha256Hash(createTicketKey(ticket, code.getCodeVersion())));
        }
    }

    // 신규 모바일 티켓의 최초 입장 인증 권한을 발급한다.
    // TicketService의 티켓 발급 메서드에서 호출한다.
    //
    // MANDATORY를 사용하여 기존 결제 승인 트랜잭션에 참여한다.
    // 인증정보 발급 실패 시 티켓 발급과 내부 결제 승인 반영도
    // 함께 롤백되도록 처리한다.
    @Transactional(propagation = Propagation.MANDATORY)
    public void issueInitialAccessCode(Ticket ticket) {

        // 저장된 ACTIVE 티켓에 대해서만 최초 인증정보를 발급한다.
        if (ticket.getTicketId() == null
                || !"ACTIVE".equals(ticket.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "입장 인증정보를 발급할 수 없는 티켓입니다."
            );
        }

        // ticket_access_code 테이블에서 해당 티켓의
        // 기존 인증정보 발급 이력을 확인한다.
        //
        // 이미 발급 이력이 존재하면 신규 발급하지 않는다.
        // 결제 승인 재처리 과정에서의 중복 발급을 방지한다.
        if (ticketAccessCodeRepository
                .findFirstByTicketIdOrderByCodeVersionDesc(
                        ticket.getTicketId()
                ).isPresent()) {

            return;
        }

        // 최초 입장 인증 권한의 발급 버전은 1이다.
        int codeVersion = 1;

        // 서버 비밀키와 티켓별 식별정보를 이용하여
        // 티켓별 독립 인증키를 생성한다.
        byte[] ticketKey = createTicketKey(ticket, codeVersion);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        TicketAccessCode accessCode = new TicketAccessCode();

        accessCode.setTicketId(ticket.getTicketId());
        accessCode.setCodeVersion(codeVersion);

        // 티켓별 인증키의 SHA-256 해시값만 DB에 저장한다.
        // 인증키 원문과 동적 QR 토큰은 저장하지 않는다.
        accessCode.setTokenHash(createSha256Hash(ticketKey));

        accessCode.setStatus("ACTIVE");
        accessCode.setIssuedAt(now);
        accessCode.setRevokedAt(null);
        accessCode.setUsedAt(null);

        ticketAccessCodeRepository.save(accessCode);
    }

    // 양도 완료 과정에서 기존 소유자의 입장 인증 권한을 폐기한다.
    //
    // ticket_access_code 테이블의 ACTIVE 인증정보를 조회하여
    // 상태를 REVOKED로 변경하고 폐기 시각을 저장한다.
    //
    // 호출하는 서비스에서 Ticket의 비관적 잠금을 먼저 획득하고
    // 기존 소유권 및 양도 주문 상태를 검증해야 한다.
    //
    // MANDATORY를 사용하여 양도 완료 트랜잭션에 참여한다.
    // 소유권 이전 또는 신규 코드 발급 실패 시 함께 롤백한다.
    //
    // 폐기된 코드의 ID는 ticket_transfer_history에 기록한다.
    @Transactional(propagation = Propagation.MANDATORY)
    public Long revokeForTransfer(
            Ticket ticket,
            LocalDateTime now
    ) {

        if (ticket.getTicketId() == null
                || !"LOCKED".equals(ticket.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "양도 가능한 티켓 상태가 아닙니다."
            );
        }

        TicketAccessCode accessCode = ticketAccessCodeRepository
                .findByTicketIdAndStatus(
                        ticket.getTicketId(),
                        "ACTIVE"
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "폐기할 입장 인증정보가 없습니다."
                ));

        accessCode.setStatus("REVOKED");
        accessCode.setRevokedAt(now);

        // 신규 ACTIVE 인증정보를 저장하기 전에
        // 기존 인증정보의 폐기 상태를 DB에 반영한다.
        //
        // flush는 트랜잭션 커밋이 아니므로
        // 이후 처리 실패 시 기존 코드 폐기도 롤백된다.
        ticketAccessCodeRepository.saveAndFlush(accessCode);

        return accessCode.getAccessCodeId();
    }

    // 티켓 소유권 이전 이후 신규 소유자의 입장 인증 권한을 발급한다.
    //
    // 기존 티켓 ID는 유지하고 신규 소유자 ID와
    // 증가된 code_version을 이용하여 새로운 인증키를 생성한다.
    //
    // 호출하는 서비스에서 기존 인증정보 폐기 및
    // 티켓 소유권 변경을 먼저 수행해야 한다.
    //
    // 기존 최초 발급 메서드와 달리 발급 이력을 유지하면서
    // 가장 최근 발급 버전에 1을 더하여 신규 인증정보를 저장한다.
    //
    // 신규 코드의 ID는 ticket_transfer_history에 기록한다.
    @Transactional(propagation = Propagation.MANDATORY)
    public Long reissueForTransfer(
            Ticket ticket,
            Long oldAccessCodeId,
            LocalDateTime now
    ) {

        if (ticket.getTicketId() == null
                || ticket.getOwnerMemberId() == null
                || !"LOCKED".equals(ticket.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "입장 인증정보를 재발급할 수 없는 티켓입니다."
            );
        }

        // 해당 티켓의 가장 최근 입장 인증정보를 조회한다.
        TicketAccessCode latest = ticketAccessCodeRepository
                .findFirstByTicketIdOrderByCodeVersionDesc(
                        ticket.getTicketId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "기존 입장 인증정보가 없습니다."
                ));

        // 직전에 폐기한 코드가 가장 최근 발급된 코드인지 확인한다.
        // 기존 ACTIVE 코드가 남아 있으면 신규 발급을 중단한다.
        if (!latest.getAccessCodeId().equals(oldAccessCodeId)
                || !"REVOKED".equals(latest.getStatus())
                || ticketAccessCodeRepository
                .findByTicketIdAndStatus(
                        ticket.getTicketId(),
                        "ACTIVE"
                ).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "기존 입장 인증정보의 폐기 상태가 올바르지 않습니다."
            );
        }

        // 가장 최근 발급 버전을 기준으로 다음 버전을 결정한다.
        int codeVersion = Math.incrementExact(
                latest.getCodeVersion()
        );

        // 변경된 티켓 소유자와 신규 발급 버전을 이용하여
        // 새로운 티켓별 인증키를 생성한다.
        byte[] ticketKey = createTicketKey(ticket, codeVersion);

        TicketAccessCode accessCode = new TicketAccessCode();

        accessCode.setTicketId(ticket.getTicketId());
        accessCode.setCodeVersion(codeVersion);

        // 기존 최초 발급과 동일하게 인증키의 해시값만 저장한다.
        accessCode.setTokenHash(createSha256Hash(ticketKey));

        accessCode.setStatus("ACTIVE");
        accessCode.setIssuedAt(now);
        accessCode.setRevokedAt(null);
        accessCode.setUsedAt(null);

        return ticketAccessCodeRepository
                .save(accessCode)
                .getAccessCodeId();
    }

    // 현재 로그인한 티켓 소유자의 동적 QR을 조회한다.
    // TicketRestController의 입장 코드 조회 API에서 호출한다.
    //
    // member 테이블에서 로그인 회원을 확인하고
    // ticket 테이블에서 현재 소유권과 티켓 상태를 검증한다.
    // ticket_access_code 테이블에서 ACTIVE 인증정보를 조회한다.
    //
    // 동적 QR 조회는 DB 상태를 변경하지 않는 읽기 작업이다.
    public TicketAccessCodeDTO selectAccessCode(
            Long ticketId,
            Principal principal
    ) {

        Member member = findCurrentMember(principal);

        // 최초 예매자가 아닌 현재 티켓 소유자를 기준으로 조회한다.
        // 타인 소유 티켓과 존재하지 않는 티켓은 모두 404로 처리한다.
        Ticket ticket = ticketRepository
                .findByTicketIdAndOwnerMemberId(
                        ticketId,
                        member.getMemberId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "티켓을 찾을 수 없습니다."
                ));

        // 양도 등록 중이거나 이미 사용 또는 무효화된 티켓은
        // 동적 QR을 조회할 수 없다.
        if (!"ACTIVE".equals(ticket.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "입장 코드를 조회할 수 없는 티켓 상태입니다."
            );
        }

        // 해당 티켓의 현재 ACTIVE 입장 인증정보를 조회한다.
        TicketAccessCode accessCode = ticketAccessCodeRepository
                .findByTicketIdAndStatus(ticketId, "ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "사용 가능한 입장 인증정보가 없습니다."
                ));

        // 현재 소유자와 발급 버전을 기준으로
        // 최초 발급 시 생성했던 티켓별 인증키를 재생성한다.
        byte[] ticketKey = createTicketKey(
                ticket,
                accessCode.getCodeVersion()
        );

        // 재생성한 인증키의 해시값과 DB에 저장된 해시값을 비교한다.
        // 서버 비밀키 변경 또는 기존 인증정보 불일치를 확인한다.
        String expectedHash = createSha256Hash(ticketKey);

        boolean matches = MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                accessCode.getTokenHash()
                        .getBytes(StandardCharsets.UTF_8)
        );

        if (!matches) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "입장 인증정보가 일치하지 않습니다."
            );
        }

        // 서버 UTC 시각을 기준으로 현재 QR의 시간 구간을 계산한다.
        // 동일한 60초 구간에서는 동일한 QR 토큰을 생성한다.
        Instant now = Instant.now();

        long timeWindow = Math.floorDiv(
                now.getEpochSecond(),
                refreshIntervalSeconds
        );

        long validFromEpoch =
                timeWindow * refreshIntervalSeconds;

        long expiresAtEpoch =
                validFromEpoch + refreshIntervalSeconds;

        // 티켓별 인증키와 현재 시간 구간을 이용하여
        // HMAC-SHA256 기반의 동적 QR 서명을 생성한다.
        String qrToken = createQrToken(ticket, accessCode, ticketKey, timeWindow);

        TicketAccessCodeDTO dto = new TicketAccessCodeDTO();

        dto.setAccessCodeId(
                accessCode.getAccessCodeId().toString()
        );

        dto.setTicketId(ticketId.toString());
        dto.setCodeVersion(accessCode.getCodeVersion());
        dto.setStatus(accessCode.getStatus());
        dto.setIssuedAt(accessCode.getIssuedAt());
        dto.setRevokedAt(accessCode.getRevokedAt());
        dto.setUsedAt(accessCode.getUsedAt());

        dto.setQrToken(qrToken);

        dto.setQrValidFrom(
                LocalDateTime.ofEpochSecond(
                        validFromEpoch,
                        0,
                        ZoneOffset.UTC
                )
        );

        dto.setQrExpiresAt(
                LocalDateTime.ofEpochSecond(
                        expiresAtEpoch,
                        0,
                        ZoneOffset.UTC
                )
        );

        dto.setQrRefreshIntervalSeconds(refreshIntervalSeconds);

        dto.setServerTime(
                LocalDateTime.ofInstant(now, ZoneOffset.UTC)
        );

        return dto;
    }

    // Spring Security의 로그인 정보를 이용하여
    // member 테이블에서 현재 회원을 조회한다.
    private Member findCurrentMember(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "로그인이 필요합니다."
            );
        }

        Member member = memberRepository
                .findByLoginId(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "회원 정보를 찾을 수 없습니다."
                ));

        if (!"ACTIVE".equals(member.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "이용할 수 없는 회원입니다."
            );
        }

        return member;
    }

    // 서버 비밀키를 이용하여 티켓별 독립 인증키를 생성한다.
    //
    // ticket_id, owner_member_id, code_version을 사용하므로
    // 티켓이나 현재 소유자 또는 발급 버전이 달라지면
    // 서로 다른 인증키가 생성된다.
    private byte[] createTicketKey(
            Ticket ticket,
            int codeVersion
    ) {

        String keyPayload =
                "STAGELINK-TICKET-KEY-V1"
                        + ":" + ticket.getTicketId()
                        + ":" + ticket.getOwnerMemberId()
                        + ":" + codeVersion;

        return createHmac(masterKey, keyPayload);
    }

    // 전달받은 비밀키와 문자열을 이용하여
    // HMAC-SHA256 인증값을 생성한다.
    //
    // Mac 객체는 스레드 안전성을 보장하지 않으므로
    // 요청마다 새로운 객체를 생성한다.
    private byte[] createHmac(
            SecretKeySpec key,
            String payload
    ) {

        try {

            Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(key);

            return mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "입장 인증정보 생성에 실패했습니다.",
                    e
            );
        }
    }

    // 티켓별 인증키를 SHA-256으로 해싱한다.
    // 32바이트 해시 결과를 64자리 16진수 문자열로 변환하여
    // ticket_access_code.token_hash 컬럼에 저장한다.
    private String createSha256Hash(byte[] value) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            return HexFormat.of()
                    .formatHex(digest.digest(value));

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "입장 인증정보 해시 생성에 실패했습니다.",
                    e
            );
        }
    }

    // 발급과 검증이 동일한 형식과 시간 구간을 사용한다.
    private String createQrToken(Ticket ticket, TicketAccessCode accessCode, byte[] ticketKey, long timeWindow) {
        String qrPayload =
                "STAGELINK-QR-V1"
                        + ":" + ticket.getTicketId()
                        + ":" + accessCode.getCodeVersion()
                        + ":" + timeWindow;

        SecretKeySpec qrKey =
                new SecretKeySpec(ticketKey, "HmacSHA256");

        byte[] signature = createHmac(qrKey, qrPayload);

        // QR에 포함되는 서명은 URL-safe Base64 형식으로 변환한다.
        String encodedSignature = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(signature);

        // 티켓 식별정보, 발급 버전, 시간 구간, 인증 서명을 결합한다.
        // 향후 현장 입장 처리 시 각 정보를 분리하여 검증할 수 있다.
        return qrPayload + ":" + encodedSignature;

    }

    // 티켓 잠금 후 현재 소유자와 활성 발급 버전으로 검증한다.
    public TicketAccessCode validateAccessCode(Ticket ticket, String token) {
        TicketAccessCode code = ticketAccessCodeRepository.findByTicketIdAndStatus(ticket.getTicketId(), "ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "활성 입장 코드가 없습니다."));
        byte[] key = createTicketKey(ticket, code.getCodeVersion());
        long window = Math.floorDiv(Instant.now().getEpochSecond(), refreshIntervalSeconds);
        String expected = createQrToken(ticket, code, key, window);
        if (!"ACTIVE".equals(ticket.getStatus()) || !createSha256Hash(key).equals(code.getTokenHash())
                || !MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "유효하지 않거나 만료된 QR입니다.");
        return code;
    }
}
