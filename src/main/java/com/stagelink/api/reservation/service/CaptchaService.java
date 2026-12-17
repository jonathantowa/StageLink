package com.stagelink.api.reservation.service;

import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.performance.entity.PerformanceSession;
import com.stagelink.api.performance.service.PerformanceService;
import com.stagelink.api.reservation.dto.CaptchaStatusDTO;
import com.stagelink.api.reservation.dto.CaptchaVerifyRequestDTO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.QuadCurve2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.Principal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// 공연 회차별 CAPTCHA 이미지 생성, 정답 검증 및 인증 상태 관리를 담당한다.
// CAPTCHA 정답과 인증 정보는 DB에 저장하지 않고 로그인 세션에서만 관리한다.
// 기존 예매 트랜잭션 및 좌석 비관적 잠금과 독립적으로 동작한다.
@Service
@RequiredArgsConstructor
public class CaptchaService {

    private final MemberRepository memberRepository;
    private final PerformanceService performanceService;

    // ==================================================
    // 1. CAPTCHA 정책 및 세션 관리 기준
    // ==================================================

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int CAPTCHA_LENGTH = 5;
    private static final int IMAGE_WIDTH = 200;
    private static final int IMAGE_HEIGHT = 68;

    // 보안문자 정답 유효시간 3분
    private static final long CAPTCHA_SECONDS = 180;

    // 인증 성공 이후 실시간 좌석 조회 및 선점 허용시간 10분
    private static final long VERIFIED_SECONDS = 600;

    // 최대 검증 실패 횟수 및 초과 시 재시도 제한시간
    private static final int MAX_FAILURES = 5;
    private static final long BLOCK_SECONDS = 180;

    // 반복적인 이미지 생성 요청에 대한 최소 재발급 간격
    private static final long REFRESH_INTERVAL_SECONDS = 2;

    // 하나의 로그인 세션에서 관리할 최대 회차 수
    // 무제한 회차별 상태 생성에 따른 세션 메모리 증가를 방지한다.
    private static final int MAX_SESSION_STATES = 32;

    private static final String SESSION_ATTRIBUTE =
            CaptchaService.class.getName() + ".CAPTCHA_STATES";

    private final SecureRandom secureRandom = new SecureRandom();

    // DB 테이블과 대응하지 않는 서버 세션 전용 CAPTCHA 상태이다.
    // 정답을 외부로 반환하지 않으며 Lombok ToString도 적용하지 않는다.
    private static class CaptchaState {

        private String challengeId;
        private String answer;
        private Instant challengeExpiresAt;
        private Instant verifiedUntil;
        private Instant blockedUntil;
        private Instant lastIssuedAt;
        private Instant failureWindowUntil;
        private int failedAttempts;
    }

    // 이미지 데이터와 해당 이미지의 식별자를 Controller에 전달한다.
    // 실제 CAPTCHA 정답은 포함하지 않는다.
    public record CaptchaImage(String challengeId, byte[] image) {
    }

    // ==================================================
    // 2. CAPTCHA 이미지 발급 및 새로고침
    // ==================================================

    // 로그인 회원과 공연 회차를 검증하고 새로운 CAPTCHA 이미지를 생성한다.
    // 최초 발급과 새로고침은 동일한 업무 메서드를 사용한다.
    // 기존 이미지의 정답은 폐기하지만 실패 횟수는 초기화하지 않는다.
    public CaptchaImage issueCaptcha(Long sessionId, Principal principal, HttpSession httpSession) {

        Member member = findActiveMember(principal);
        validatePerformanceSession(sessionId);

        synchronized (httpSession) {

            Instant now = Instant.now();
            CaptchaState state = getState(httpSession, member.getMemberId(), sessionId, true, now);

            normalizeState(state, now);
            validateNotBlocked(state, now);

            // 이미 인증된 회차는 인증 유효시간이 종료되기 전까지 재발급하지 않는다.
            if (isVerified(state, now)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 보안문자 인증이 완료되었습니다.");
            }

            // 연속적인 이미지 발급 및 새로고침 요청을 제한한다.
            if (state.lastIssuedAt != null &&
                    now.isBefore(state.lastIssuedAt.plusSeconds(REFRESH_INTERVAL_SECONDS))) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "잠시 후 보안문자를 다시 발급해주세요.");
            }

            // SecureRandom을 사용하여 새로운 정답과 이미지 식별자를 생성한다.
            String answer = generateAnswer();
            String challengeId = UUID.randomUUID().toString();

            // 이미지 생성에 실패한 경우 기존 상태를 변경하지 않는다.
            byte[] image = generateImage(answer);

            // 이전 이미지의 정답을 새로운 정답으로 교체하여 재사용을 차단한다.
            state.challengeId = challengeId;
            state.answer = answer;
            state.lastIssuedAt = now;
            state.challengeExpiresAt = now.plusSeconds(CAPTCHA_SECONDS);

            return new CaptchaImage(challengeId, image);
        }
    }

    // ==================================================
    // 3. CAPTCHA 정답 검증
    // ==================================================

    // 로그인 회원이 제출한 정답을 해당 회원 및 회차의 서버 세션 정보와 비교한다.
    // 세션 동기화를 통해 동일 보안문자에 대한 동시 검증 및 중복 사용을 방지한다.
    public CaptchaStatusDTO verifyCaptcha(Long sessionId, CaptchaVerifyRequestDTO request,
                                          Principal principal, HttpSession httpSession) {

        Member member = findActiveMember(principal);
        validatePerformanceSession(sessionId);

        synchronized (httpSession) {

            Instant now = Instant.now();
            CaptchaState state = getState(httpSession, member.getMemberId(), sessionId, false, now);

            if (state == null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "보안문자를 먼저 발급해주세요.");
            }

            normalizeState(state, now);
            validateNotBlocked(state, now);

            // 인증 성공 후 기존 보안문자 검증 요청을 다시 실행할 수 없다.
            if (isVerified(state, now)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용된 보안문자입니다.");
            }

            // 만료되거나 이미 폐기된 보안문자는 검증하지 않는다.
            if (state.answer == null || state.challengeId == null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "보안문자가 만료되었습니다. 다시 발급해주세요.");
            }

            // 이미지 새로고침 이전의 식별자로 제출된 요청을 차단한다.
            if (!state.challengeId.equals(request.getChallengeId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "현재 발급된 보안문자를 사용해주세요.");
            }

            // 정답이 일치하지 않으면 회차별 실패 횟수를 증가시킨다.
            // 이미지 새로고침을 수행하더라도 실패 횟수는 유지한다.
            if (!state.answer.equals(request.getAnswer())) {

                if (state.failureWindowUntil == null) {
                    state.failureWindowUntil = now.plusSeconds(CAPTCHA_SECONDS);
                }

                state.failedAttempts++;

                // 최대 실패 횟수에 도달하면 현재 정답을 폐기하고 재시도를 제한한다.
                if (state.failedAttempts >= MAX_FAILURES) {

                    state.blockedUntil = now.plusSeconds(BLOCK_SECONDS);
                    state.failureWindowUntil = null;

                    clearChallenge(state);

                    throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "보안문자 검증 횟수를 초과하였습니다. 3분 후 다시 시도해주세요.");
                }

                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "보안문자가 일치하지 않습니다.");
            }

            // 정답이 일치하면 해당 회원과 회차의 인증 유효시간을 설정한다.
            state.verifiedUntil = now.plusSeconds(VERIFIED_SECONDS);
            state.failedAttempts = 0;
            state.failureWindowUntil = null;
            state.blockedUntil = null;

            // 인증에 사용한 정답 및 식별자를 즉시 폐기하여 재사용을 방지한다.
            clearChallenge(state);

            return toStatusDTO(sessionId, state, now);
        }
    }

    // ==================================================
    // 4. CAPTCHA 인증 상태 조회
    // ==================================================

    // React 좌석 선택 화면 진입 및 새로고침 시 현재 인증 상태를 반환한다.
    // 인증 여부, 남은 유효시간 및 남은 검증 횟수만 반환한다.
    public CaptchaStatusDTO selectCaptchaStatus(Long sessionId, Principal principal,
                                                HttpSession httpSession) {

        Member member = findActiveMember(principal);
        validatePerformanceSession(sessionId);

        synchronized (httpSession) {

            Instant now = Instant.now();
            CaptchaState state = getState(httpSession, member.getMemberId(), sessionId, false, now);

            if (state != null) {
                normalizeState(state, now);
            }

            return toStatusDTO(sessionId, state, now);
        }
    }

    // ==================================================
    // 5. 실시간 좌석 조회 및 선점 접근 검증
    // ==================================================

    // ReservationRestController의 실시간 좌석 조회 및 선점 API에서 호출한다.
    // 기존 예매 트랜잭션이 시작되기 전에 CAPTCHA 인증 여부를 확인한다.
    // CAPTCHA 인증은 해당 회원과 회차에 대해서만 유효하다.
    public void validateVerified(Long sessionId, Principal principal, HttpSession httpSession) {

        Member member = findActiveMember(principal);

        if (httpSession == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "보안문자 인증이 필요합니다.");
        }

        synchronized (httpSession) {

            Instant now = Instant.now();
            CaptchaState state = getState(httpSession, member.getMemberId(), sessionId, false, now);

            if (state == null || !isVerified(state, now)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "보안문자 인증이 필요하거나 만료되었습니다.");
            }
        }
    }

    // ==================================================
    // 6. 회원 및 공연 회차 유효성 검증
    // ==================================================

    // member 테이블의 login_id와 status를 이용하여 정상 회원을 조회한다.
    // Principal을 사용하므로 요청 데이터에 포함된 회원 ID를 신뢰하지 않는다.
    private Member findActiveMember(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        Member member = memberRepository.findByLoginId(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "회원 정보를 찾을 수 없습니다."));

        if (!"ACTIVE".equals(member.getStatus())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이용할 수 없는 회원입니다.");
        }

        return member;
    }

    // PerformanceService의 기존 조회 메서드를 재사용한다.
    // 존재하지 않는 회차 및 공개되지 않은 공연에 대한 CAPTCHA 발급을 방지한다.
    private void validatePerformanceSession(Long sessionId) {

        PerformanceSession session = performanceService.findNonDraftSession(sessionId);
        performanceService.findPublishedPerformance(session.getPerformanceId());
    }

    // ==================================================
    // 7. 세션별 CAPTCHA 상태 관리
    // ==================================================

    // 로그인 세션 내부에서 회원 ID와 공연 회차 ID를 조합하여 상태를 관리한다.
    // 서로 다른 회원 및 회차의 CAPTCHA 인증 정보를 공유하지 않는다.
    // 반드시 httpSession 동기화 영역 내부에서 호출한다.
    @SuppressWarnings("unchecked")
    private CaptchaState getState(HttpSession httpSession, Long memberId,
                                  Long sessionId, boolean create, Instant now) {

        Map<String, CaptchaState> states =
                (Map<String, CaptchaState>) httpSession.getAttribute(SESSION_ATTRIBUTE);

        if (states == null) {

            if (!create) {
                return null;
            }

            states = new HashMap<>();
            httpSession.setAttribute(SESSION_ATTRIBUTE, states);
        }

        // 유효한 정답, 인증 정보 및 실패 제한이 모두 종료된 상태를 제거한다.
        states.entrySet().removeIf(entry -> {

            CaptchaState state = entry.getValue();

            normalizeState(state, now);

            return state.answer == null &&
                    !isVerified(state, now) &&
                    state.failedAttempts == 0 &&
                    state.blockedUntil == null &&
                    (state.lastIssuedAt == null ||
                            !now.isBefore(state.lastIssuedAt.plusSeconds(REFRESH_INTERVAL_SECONDS)));
        });

        String key = memberId + ":" + sessionId;

        CaptchaState state = states.get(key);

        if (state == null && create) {

            // 하나의 로그인 세션에서 무제한 상태가 생성되는 것을 방지한다.
            if (states.size() >= MAX_SESSION_STATES) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "보안문자 요청이 너무 많습니다. 잠시 후 다시 시도해주세요.");
            }

            state = new CaptchaState();
            states.put(key, state);
        }

        return state;
    }

    // 만료된 정답, 인증 정보 및 실패 제한 상태를 정리한다.
    // 이미지 새로고침과 정답 유효시간 만료만으로 실패 횟수를 초기화하지 않는다.
    private void normalizeState(CaptchaState state, Instant now) {

        if (state.challengeExpiresAt != null &&
                !now.isBefore(state.challengeExpiresAt)) {
            clearChallenge(state);
        }

        if (state.verifiedUntil != null &&
                !now.isBefore(state.verifiedUntil)) {
            state.verifiedUntil = null;
        }

        if (state.blockedUntil != null &&
                !now.isBefore(state.blockedUntil)) {

            state.blockedUntil = null;
            state.failedAttempts = 0;
            state.failureWindowUntil = null;
        }

        // 실패 횟수는 최초 실패 시점부터 3분 동안 누적한다.
        if (state.blockedUntil == null &&
                state.failureWindowUntil != null &&
                !now.isBefore(state.failureWindowUntil)) {

            state.failedAttempts = 0;
            state.failureWindowUntil = null;
        }
    }

    // 기존 CAPTCHA 정답과 식별자를 폐기한다.
    private void clearChallenge(CaptchaState state) {

        state.challengeId = null;
        state.answer = null;
        state.challengeExpiresAt = null;
    }

    // 해당 회차의 인증 성공 상태 및 유효시간을 확인한다.
    private boolean isVerified(CaptchaState state, Instant now) {

        return state.verifiedUntil != null &&
                now.isBefore(state.verifiedUntil);
    }

    // 실패 횟수 초과로 재시도가 제한된 상태인지 확인한다.
    private void validateNotBlocked(CaptchaState state, Instant now) {

        if (state.blockedUntil != null &&
                now.isBefore(state.blockedUntil)) {

            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "보안문자 검증이 일시적으로 제한되었습니다.");
        }
    }

    // ==================================================
    // 8. CAPTCHA 정답 생성
    // ==================================================

    // SecureRandom을 사용하여 영문 대문자 5자리를 무작위로 생성한다.
    // 생성된 문자열은 이미지 생성 및 서버 세션 정답 관리에만 사용한다.
    private String generateAnswer() {

        StringBuilder answer = new StringBuilder(CAPTCHA_LENGTH);

        for (int i = 0; i < CAPTCHA_LENGTH; i++) {
            answer.append(CHARACTERS.charAt(secureRandom.nextInt(CHARACTERS.length())));
        }

        return answer.toString();
    }

    // ==================================================
    // 9. CAPTCHA PNG 이미지 생성
    // ==================================================

    // Java 기본 BufferedImage와 Graphics2D를 사용하여 이미지를 생성한다.
    // 어두운 배경과 밝은 문자를 적용하여 보안문자의 가독성을 확보한다.
    // 문자별 회전과 위치 변형 및 작은 점 노이즈를 적용한다.
    // 외부 CAPTCHA 라이브러리 및 이미지 생성 서비스를 사용하지 않는다.
    private byte[] generateImage(String answer) {

        BufferedImage image = new BufferedImage(
                IMAGE_WIDTH, IMAGE_HEIGHT, BufferedImage.TYPE_INT_RGB);

        Graphics2D graphics = image.createGraphics();

        try {

            // 이미지와 문자의 경계를 부드럽게 처리한다.
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // 짙은 올리브색 배경을 적용한다.
            graphics.setColor(new Color(85, 70, 0));
            graphics.fillRect(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);

            // 문자 식별을 과도하게 방해하지 않는 작은 점 노이즈를 생성한다.
            for (int i = 0; i < 150; i++) {

                graphics.setColor(new Color(
                        150 + secureRandom.nextInt(80),
                        140 + secureRandom.nextInt(80),
                        80 + secureRandom.nextInt(80)));

                int x = secureRandom.nextInt(IMAGE_WIDTH);
                int y = secureRandom.nextInt(IMAGE_HEIGHT);
                int size = secureRandom.nextInt(5) == 0 ? 2 : 1;

                graphics.fillRect(x, y, size, size);
            }

            // 이미지 전체에 얇은 곡선 노이즈를 적용한다.
            graphics.setColor(new Color(145, 170, 110));
            graphics.setStroke(new BasicStroke(0.8f));

            graphics.draw(new QuadCurve2D.Double(
                    0, 31,
                    IMAGE_WIDTH / 2.0, 20 + secureRandom.nextInt(24),
                    IMAGE_WIDTH, 31));

            // 밝은 아이보리색 문자와 균일한 글자 크기를 적용한다.
            graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 28));
            graphics.setColor(new Color(255, 244, 176));

            FontMetrics metrics = graphics.getFontMetrics();

            // 모든 문자가 이미지 중앙에 균등한 간격으로 배치되도록 계산한다.
            int spacing = 34;
            int startX = (IMAGE_WIDTH - spacing * answer.length()) / 2;

            // 문자별 위치와 회전 각도를 제한하여 문자 간 겹침을 방지한다.
            for (int i = 0; i < answer.length(); i++) {

                String character = String.valueOf(answer.charAt(i));

                int centerX = startX + spacing * i + spacing / 2;
                int baseline = 43 + secureRandom.nextInt(5) - 2;
                int characterWidth = metrics.stringWidth(character);

                double angle = Math.toRadians(secureRandom.nextInt(9) - 4);

                AffineTransform original = graphics.getTransform();

                graphics.rotate(angle, centerX, baseline - 10);
                graphics.drawString(character, centerX - characterWidth / 2, baseline);
                graphics.setTransform(original);
            }

        } finally {

            // 이미지 생성에 사용한 Graphics2D 자원을 반환한다.
            graphics.dispose();
        }

        // 생성된 이미지를 PNG 바이트 배열로 변환하여 Controller에 전달한다.
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            if (!ImageIO.write(image, "png", output)) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "보안문자 이미지 생성에 실패하였습니다.");
            }

            return output.toByteArray();

        } catch (IOException exception) {

            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "보안문자 이미지 생성에 실패하였습니다.");
        }
    }

    // ==================================================
    // 10. CAPTCHA 상태 DTO 변환
    // ==================================================

    // 서버 세션의 인증 상태를 React 응답 DTO로 변환한다.
    // 정답, 내부 상태 객체 및 로그인 세션 식별자는 반환하지 않는다.
    private CaptchaStatusDTO toStatusDTO(Long sessionId, CaptchaState state, Instant now) {

        CaptchaStatusDTO dto = new CaptchaStatusDTO();

        dto.setSessionId(sessionId.toString());

        if (state == null) {

            dto.setVerified(false);
            dto.setChallengeIssued(false);
            dto.setBlocked(false);
            dto.setRemainingAttempts(MAX_FAILURES);

            return dto;
        }

        dto.setVerified(isVerified(state, now));
        dto.setChallengeIssued(state.answer != null);
        dto.setBlocked(state.blockedUntil != null && now.isBefore(state.blockedUntil));

        dto.setRemainingAttempts(Math.max(0, MAX_FAILURES - state.failedAttempts));
        dto.setChallengeRemainingSeconds(remainingSeconds(state.challengeExpiresAt, now));
        dto.setVerificationRemainingSeconds(remainingSeconds(state.verifiedUntil, now));

        Instant refreshAvailableAt = state.lastIssuedAt == null ? null :
                state.lastIssuedAt.plusSeconds(REFRESH_INTERVAL_SECONDS);

        dto.setRetryAfterSeconds(Math.max(
                remainingSeconds(state.blockedUntil, now),
                remainingSeconds(refreshAvailableAt, now)));

        return dto;
    }

    // 만료시간까지 남은 초를 반환하며 이미 만료된 경우 0을 반환한다.
    private long remainingSeconds(Instant expiresAt, Instant now) {

        if (expiresAt == null || !now.isBefore(expiresAt)) {
            return 0;
        }

        long millis = expiresAt.toEpochMilli() - now.toEpochMilli();

        return (millis + 999) / 1000;
    }
}