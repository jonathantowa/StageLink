package com.stagelink.api.transfer.service;

import com.stagelink.api.cancellation.dto.CancellationFeeRuleDTO;
import com.stagelink.api.transfer.dto.TransferListingDTO;
import com.stagelink.api.transfer.dto.TransferPreviewDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.text.NumberFormat;
import java.util.Locale;

// 공식 티켓 양도 자동 만료 안내 이메일을 발송한다.
//
// 사용 데이터:
// 1. member: 판매자의 가입 이메일
// 2. transfer_listing: 자동 만료된 양도 매물 정보
// 3. performance: 공연 정보
// 4. performance_session: 공연 시작 시각
// 5. cancellation_policy: 예매 당시 취소 정책
// 6. cancellation_fee_rule: 현재 및 다음 취소 수수료 규칙
//
// 위 데이터는 TransferService에서 조회하여 전달한다.
// 본 Service에서는 Repository를 직접 호출하지 않는다.
//
// notification 테이블을 사용하지 않으며,
// 별도의 이메일 발송 이력을 DB에 저장하지 않는다.
//
// 양도 매물 만료 및 티켓 복구 트랜잭션이
// 정상적으로 커밋된 이후 호출한다.
//
// 이메일 발송 실패로 이미 완료된 거래 상태를
// 되돌리지 않도록 별도의 트랜잭션을 사용하지 않는다.
@Service
@RequiredArgsConstructor
public class TransferMailService {

    private final JavaMailSender javaMailSender;

    // 이메일 발송 활성화 여부.
    // 개발 환경에서는 기본적으로 비활성화한다.
    @Value("${transfer.mail.enabled:false}")
    private boolean mailEnabled;

    // 이메일 발신자 주소.
    @Value("${transfer.mail.from:}")
    private String fromAddress;

    // 이메일에 표시되는 시각은 한국 시간으로 변환한다.
    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter
                    .ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withZone(KOREA_ZONE);


    // ==================================================
    // 1. 양도 자동 만료 안내 이메일 발송
    // ==================================================

    // 처리 순서:
    // 1. 이메일 발송 활성화 여부 확인
    // 2. 발신자 및 수신자 이메일 확인
    // 3. 자동 만료 안내 제목 및 본문 생성
    // 4. SMTP 서버를 통해 이메일 발송
    // 5. 발송 성공 또는 실패 결과 반환
    //
    // 실제 DB 상태는 변경하지 않는다.
    //
    // 반환값:
    // true: SMTP 서버에 이메일 발송 요청 성공
    // false: 발송 비활성화 또는 발송 실패
    public boolean sendExpirationMail(
            String recipientEmail,
            TransferListingDTO listing,
            TransferPreviewDTO preview,
            Instant expiredAt
    ) {

        // SMTP 환경설정이 완료되지 않은 개발 환경에서는
        // 실제 이메일 발송을 수행하지 않는다.
        if (!mailEnabled) {
            return false;
        }

        // 발신자 또는 수신자 이메일이 없는 경우
        // 이메일 발송을 수행하지 않는다.
        if (fromAddress == null
                || fromAddress.isBlank()
                || recipientEmail == null
                || recipientEmail.isBlank()) {

            return false;
        }

        try {

            SimpleMailMessage message =
                    new SimpleMailMessage();

            message.setFrom(fromAddress);
            message.setTo(recipientEmail);

            message.setSubject(
                    "[StageLink] 공식 티켓 양도 자동 만료 안내"
            );

            message.setText(
                    createExpirationContent(
                            listing,
                            preview,
                            expiredAt
                    )
            );

            javaMailSender.send(message);

            return true;

        } catch (MailException | IllegalArgumentException e) {

            // 이메일 발송 실패는 양도 매물 만료 및
            // 티켓 복구 결과에 영향을 주지 않는다.
            //
            // 별도의 Logger 및 로그 설정은 추가하지 않는다.
            // 반환값을 통해 호출한 Service에 실패를 전달한다.
            return false;
        }
    }


    // ==================================================
    // 2. 자동 만료 안내 이메일 본문 생성
    // ==================================================

    // 공연 및 양도 매물 정보와 취소 수수료 정보를
    // 일반 텍스트 이메일 형식으로 구성한다.
    //
    // 자동 환불은 수행하지 않으므로
    // 판매자가 직접 예매 취소 여부를 결정하도록 안내한다.
    private String createExpirationContent(
            TransferListingDTO listing,
            TransferPreviewDTO preview,
            Instant expiredAt
    ) {

        StringBuilder content = new StringBuilder();

        content.append("안녕하세요. StageLink입니다.\n\n");

        content.append(
                "등록하신 공식 티켓 양도 매물이 "
                        + "설정된 양도 가능 기간 내에 "
                        + "거래되지 않아 자동 만료되었습니다.\n\n"
        );


        // --------------------------------------------------
        // 공연 및 양도 매물 정보
        // --------------------------------------------------

        content.append("[공연 및 양도 정보]\n");

        content.append("공연명: ")
                .append(formatText(
                        listing.getPerformanceTitle()
                ))
                .append("\n");

        content.append("공연장: ")
                .append(formatText(
                        listing.getVenueName()
                ))
                .append("\n");

        content.append("공연 시작 시각: ")
                .append(formatDateTime(
                        listing.getStartsAt()
                ))
                .append("\n");

        content.append("좌석 등급: ")
                .append(formatText(
                        listing.getGradeName()
                ))
                .append("\n");

        content.append("좌석: ")
                .append(formatText(
                        listing.getSeatLabel()
                ))
                .append("\n");

        content.append("티켓 취득금액: ")
                .append(formatAmount(
                        preview.getAcquisitionAmount()
                ))
                .append("\n");

        content.append("양도 등록금액: ")
                .append(formatAmount(
                        listing.getAskingPrice()
                ))
                .append("\n");

        content.append("양도 유형: ")
                .append(formatMatchingType(
                        listing.getMatchingType()
                ))
                .append("\n");

        content.append("설정한 양도 마감 시각: ")
                .append(formatDateTime(
                        listing.getExpiresAt()
                ))
                .append("\n");

        content.append("자동 만료 처리 시각: ")
                .append(formatDateTime(expiredAt))
                .append("\n");

        content.append("양도 상태: 기간 만료\n");

        content.append("티켓 상태: 사용 가능 상태로 복구\n\n");


        // --------------------------------------------------
        // 현재 예매 취소 및 예상 환불정보
        // --------------------------------------------------

        content.append("[현재 예매 취소 및 환불정보]\n");

        if (Boolean.TRUE.equals(preview.getCancellable())) {

            content.append("예매 취소 가능 여부: 가능\n");

            content.append("예매 취소 마감 시각: ")
                    .append(formatDateTime(
                            preview.getCancelClosesAt()
                    ))
                    .append("\n");

            content.append("환불 기준 금액: ")
                    .append(formatAmount(
                            preview.getRefundableBaseAmount()
                    ))
                    .append("\n");

            content.append("현재 취소 수수료율: ")
                    .append(formatFeeRule(
                            preview.getCurrentFeeRule(),
                            preview.getCurrentCancelFeeAmount()
                    ))
                    .append("\n");

            content.append("현재 취소 수수료: ")
                    .append(formatAmount(
                            preview.getCurrentCancelFeeAmount()
                    ))
                    .append("\n");

            content.append("현재 예상 환불금액: ")
                    .append(formatAmount(
                            preview.getCurrentRefundAmount()
                    ))
                    .append("\n\n");

        } else {

            content.append(
                    "현재 원예매 취소가 불가능한 상태입니다.\n\n"
            );
        }


        // --------------------------------------------------
        // 다음 취소 수수료 변경 안내
        // --------------------------------------------------

        if (Boolean.TRUE.equals(preview.getCancellable())
                && preview.getNextFeeStartsAt() != null
                && preview.getNextFeeRule() != null) {

            content.append("[다음 취소 수수료 변경 안내]\n");

            content.append("변경 적용 시각: ")
                    .append(formatDateTime(
                            preview.getNextFeeStartsAt()
                    ))
                    .append("\n");

            content.append("변경 후 취소 수수료율: ")
                    .append(formatFeeRule(
                            preview.getNextFeeRule(),
                            preview.getNextCancelFeeAmount()
                    ))
                    .append("\n");

            content.append("변경 후 취소 수수료: ")
                    .append(formatAmount(
                            preview.getNextCancelFeeAmount()
                    ))
                    .append("\n");

            content.append("변경 후 예상 환불금액: ")
                    .append(formatAmount(
                            preview.getNextRefundAmount()
                    ))
                    .append("\n\n");
        }


        // --------------------------------------------------
        // 이용자 후속 조치 안내
        // --------------------------------------------------

        content.append("[이용 안내]\n");

        content.append(
                "양도 매물의 자동 만료로 기존 예매가 "
                        + "자동 취소되거나 환불되지는 않습니다.\n"
        );

        content.append(
                "복구된 티켓은 StageLink의 "
                        + "내 티켓 메뉴에서 확인할 수 있습니다.\n"
        );

        content.append(
                "예매 취소가 가능한 경우 회원님께서 "
                        + "직접 취소 여부를 결정하실 수 있습니다.\n"
        );

        content.append(
                "위 예상 환불금액은 안내 시점의 기준이며, "
                        + "실제 환불금액은 취소 요청 시점의 "
                        + "정책에 따라 달라질 수 있습니다.\n\n"
        );

        content.append("모든 표시 시각은 한국 시간 기준입니다.\n\n");

        content.append("감사합니다.\n");
        content.append("StageLink\n");

        return content.toString();
    }


    // ==================================================
    // 3. 취소 수수료 표시
    // ==================================================

    // 정률 수수료는 백분율로 표시한다.
    // 정액 수수료는 원 단위 금액으로 표시한다.
    //
    // 예매 당일 무료 취소 등의 예외로
    // 실제 수수료가 0원이면 무료로 표시한다.
    private String formatFeeRule(
            CancellationFeeRuleDTO rule,
            Long actualFeeAmount
    ) {

        if (actualFeeAmount != null
                && actualFeeAmount == 0L) {

            return "0원 (수수료 없음)";
        }

        if (rule == null) {
            return "해당 없음";
        }

        if ("RATE".equals(rule.getFeeType())
                && rule.getFeeRatePct() != null) {

            return rule.getFeeRatePct()
                    .stripTrailingZeros()
                    .toPlainString() + "%";
        }

        if ("FIXED".equals(rule.getFeeType())) {

            return formatAmount(
                    rule.getFeeFixedAmount()
            ) + " (정액)";
        }

        return "해당 없음";
    }


    // ==================================================
    // 4. 금액 표시 형식 변환
    // ==================================================

    // 예: 150000 → 150,000원
    private String formatAmount(Long amount) {

        if (amount == null) {
            return "해당 없음";
        }

        return NumberFormat
                .getIntegerInstance(Locale.KOREA)
                .format(amount) + "원";
    }


    // ==================================================
    // 5. 시각 표시 형식 변환
    // ==================================================

    // UTC Instant를 한국 시간으로 변환하여 표시한다.
    private String formatDateTime(Instant instant) {

        if (instant == null) {
            return "해당 없음";
        }

        return DATE_TIME_FORMATTER.format(instant);
    }


    // ==================================================
    // 6. 양도 유형 표시
    // ==================================================

    private String formatMatchingType(String matchingType) {

        if ("PUBLIC".equals(matchingType)) {
            return "공개 양도";
        }

        if ("DESIGNATED".equals(matchingType)) {
            return "지정 양도";
        }

        return "해당 없음";
    }


    // ==================================================
    // 7. 문자열 표시
    // ==================================================

    private String formatText(String value) {

        return value == null || value.isBlank()
                ? "해당 없음"
                : value;
    }
}