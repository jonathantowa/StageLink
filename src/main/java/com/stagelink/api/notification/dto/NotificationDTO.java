package com.stagelink.api.notification.dto;

import java.time.Instant;

// 회원에게 표시할 내용만 전달한다.
public record NotificationDTO(String notificationId, String notificationType, String title,
                              String content, Instant createdAt, Instant readAt) {}
