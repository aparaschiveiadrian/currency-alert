package dev.adrianaparaschivei.notificationservice.service.impl;

import dev.adrianaparaschivei.notificationservice.model.AlertTriggeredMessage;
import dev.adrianaparaschivei.notificationservice.model.NotificationStats;
import dev.adrianaparaschivei.notificationservice.model.entity.PendingNotification;
import dev.adrianaparaschivei.notificationservice.model.enums.NotificationStatusEnum;
import dev.adrianaparaschivei.notificationservice.repository.PendingNotificationRepository;
import dev.adrianaparaschivei.notificationservice.service.PendingNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

//service used for:
//  - saving failed notifications for retry in DB
//  - fetching notifications ready for retry
//  - updating status after retry
@Service
@RequiredArgsConstructor
@Slf4j
public class PendingNotificationServiceImpl implements PendingNotificationService {

  private final PendingNotificationRepository repository;

//  save a failed notification for retry
//  - called from circuit breaker fallback.
  @Transactional
  @Override
  public PendingNotification saveForRetry(AlertTriggeredMessage message, String errorMessage) {
    log.info("Saving notification for retry: alertId={}, userEmail={}",
            message.getAlertId(), message.getUserEmail());

    PendingNotification pending = PendingNotification.builder()
            .alertId(message.getAlertId())
            .userEmail(message.getUserEmail())
            .assetName(message.getAssetName())
            .targetRate(message.getTargetRate())
            .direction(message.getDirection())
            .triggeredAt(message.getTriggeredAt())
            .status(NotificationStatusEnum.PENDING)
            .retryCount(0)
            .nextRetryAt(OffsetDateTime.now().plusMinutes(2))
            .lastError(errorMessage)
            .build();

    PendingNotification saved = repository.save(pending);

    log.info("Notification saved for retry: id={}, nextRetryAt={}",
            saved.getId(), saved.getNextRetryAt());

    return saved;
  }

  @Transactional(readOnly = true)
  @Override
  public List<PendingNotification> findReadyForRetry(int batchSize) {
    return repository.findReadyForRetry(OffsetDateTime.now(), batchSize);
  }

  @Transactional
  @Override
  public void markAsSent(PendingNotification notification) {
    notification.setStatus(NotificationStatusEnum.SENT);
    notification.setUpdatedAt(OffsetDateTime.now());
    repository.save(notification);

    log.info("Notification marked as SENT: id={}, alertId={}",
            notification.getId(), notification.getAlertId());
  }

  @Transactional
  @Override
  public void recordRetryFailure(PendingNotification notification, String errorMessage) {
    notification.setLastError(errorMessage);
    notification.incrementRetryWithBackoff();

    if (!notification.hasRetriesLeft()) {
      notification.setStatus(NotificationStatusEnum.FAILED);
      log.warn("Notification FAILED permanently: id={}, alertId={}, retries={}",
              notification.getId(), notification.getAlertId(), notification.getRetryCount());
    } else {
      log.info("Notification retry scheduled: id={}, retryCount={}, nextRetryAt={}",
              notification.getId(), notification.getRetryCount(), notification.getNextRetryAt());
    }

    repository.save(notification);
  }

  @Override
  public NotificationStats getStats() {
    return new NotificationStats(
            repository.countByStatus(NotificationStatusEnum.PENDING),
            repository.countByStatus(NotificationStatusEnum.SENT),
            repository.countByStatus(NotificationStatusEnum.FAILED)
    );
  }


}