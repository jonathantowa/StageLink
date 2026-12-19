package com.stagelink.api.notification.repository;

import com.stagelink.api.notification.entity.Notification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Notification> findLockedByNotificationId(Long notificationId);

    List<Notification> findTop20ByEmailNextRetryAtLessThanEqualOrderByEmailNextRetryAtAsc(LocalDateTime now);

    List<Notification> findTop50ByMemberIdOrderByNotificationIdDesc(Long memberId);
}
