package com.stagelink.api.notification.service;

import com.stagelink.api.notification.entity.Notification;
import com.stagelink.api.notification.dto.NotificationDTO;
import com.stagelink.api.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notifications;

    @Value("${transfer.mail.enabled:false}")
    private boolean enabled;

    // 업무 처리와 함께 저장한다. 커밋된 알림만 발송 대상이 된다.
    @Transactional
    public void create(Long memberId, String type, String title, String content) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Notification message = new Notification();
        message.setMemberId(memberId);
        message.setNotificationType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setCreatedAt(now);
        message.setEmailStatus(enabled ? "PENDING" : "NOT_REQUIRED");
        message.setEmailRetryCount(0);
        if (enabled) message.setEmailNextRetryAt(now);
        notifications.save(message);
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> recent(Long memberId) {
        return notifications.findTop50ByMemberIdOrderByNotificationIdDesc(memberId).stream()
                .map(n -> new NotificationDTO(n.getNotificationId().toString(), n.getNotificationType(),
                        n.getTitle(), n.getContent(), n.getCreatedAt().toInstant(ZoneOffset.UTC),
                        n.getReadAt() == null ? null : n.getReadAt().toInstant(ZoneOffset.UTC))).toList();
    }
}
