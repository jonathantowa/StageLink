package com.stagelink.api.notification.service;

import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.notification.entity.Notification;
import com.stagelink.api.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class MailService {

    private final NotificationRepository notifications;
    private final MemberRepository members;
    private final JavaMailSender sender;
    private final PlatformTransactionManager transactionManager;

    @Value("${transfer.mail.enabled:false}")
    private boolean enabled;

    @Value("${transfer.mail.from:}")
    private String from;

    @Value("${stagelink.public-url:http://localhost:8080}")
    private String publicUrl;

    @Scheduled(fixedDelay = 15000)
    public void sendPending() {
        if (!enabled || from.isBlank()) return;
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        for (Notification candidate : notifications.findTop20ByEmailNextRetryAtLessThanEqualOrderByEmailNextRetryAtAsc(
                LocalDateTime.now(ZoneOffset.UTC))) {
            Notification n = tx.execute(status -> claim(candidate.getNotificationId()));
            if (n == null) continue;
            boolean sent = send(n);
            tx.executeWithoutResult(status -> {
                Notification current = notifications.findLockedByNotificationId(n.getNotificationId()).orElseThrow();
                if (!"SENDING".equals(current.getEmailStatus())
                        || !current.getEmailRetryCount().equals(n.getEmailRetryCount())) return;
                LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
                current.setEmailStatus(sent ? "SENT" : "FAILED");
                current.setEmailSentAt(sent ? now : null);
                current.setEmailNextRetryAt(sent || current.getEmailRetryCount() >= 3
                        ? null : now.plusMinutes(1L << current.getEmailRetryCount()));
            });
        }
    }

    // 발송 중 서버가 종료되어도 다시 처리할 수 있도록 점유 기한을 지정한다.
    private Notification claim(Long id) {
        Notification n = notifications.findLockedByNotificationId(id).orElseThrow();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (n.getEmailNextRetryAt() == null || n.getEmailNextRetryAt().isAfter(now)) return null;
        if (!"PENDING".equals(n.getEmailStatus())) {
            if (n.getEmailRetryCount() >= 3) {
                n.setEmailStatus("FAILED");
                n.setEmailNextRetryAt(null);
                return null;
            }
            n.setEmailRetryCount(n.getEmailRetryCount() + 1);
        }
        n.setEmailStatus("SENDING");
        n.setEmailNextRetryAt(now.plusMinutes(5));
        return n;
    }

    private boolean send(Notification n) {
        try {
            var member = members.findById(n.getMemberId()).orElseThrow();
            if (!"ACTIVE".equals(member.getStatus())) return false;
            String path = switch (n.getNotificationType()) {
                case "TICKET" -> "/tickets";
                case "SETTLEMENT" -> "/settlements";
                default -> "/transfer/history";
            };
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(from);
            mail.setTo(member.getEmail());
            mail.setSubject("[StageLink] " + n.getTitle());
            mail.setText(n.getContent() + "\n\n로그인 후 확인하기\n" + publicUrl + path);
            sender.send(mail);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
