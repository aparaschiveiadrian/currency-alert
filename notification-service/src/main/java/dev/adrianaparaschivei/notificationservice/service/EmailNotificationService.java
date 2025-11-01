package dev.adrianaparaschivei.notificationservice.service;

import dev.adrianaparaschivei.notificationservice.model.AlertTriggeredMessage;

public interface EmailNotificationService {
  void sendAlertNotification(AlertTriggeredMessage message);
}