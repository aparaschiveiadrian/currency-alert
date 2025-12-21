package dev.adrianaparaschivei.notificationservice.service;

import dev.adrianaparaschivei.notificationservice.model.AlertTriggeredMessage;
import dev.adrianaparaschivei.notificationservice.model.NotificationStats;
import dev.adrianaparaschivei.notificationservice.model.entity.PendingNotification;

import java.util.List;

public interface PendingNotificationService {
  PendingNotification saveForRetry(AlertTriggeredMessage message, String errorMessage);
  List<PendingNotification> findReadyForRetry(int batchSize);
  void markAsSent(PendingNotification notification);
  void recordRetryFailure(PendingNotification notification, String errorMessage);
  NotificationStats getStats();
}
