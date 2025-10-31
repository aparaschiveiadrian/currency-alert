package dev.adrianaparaschivei.alertservice.service;

import dev.adrianaparaschivei.alertservice.model.event.AlertTriggeredMessage;

public interface AlertNotificationService {
  void publishAlertTriggered(AlertTriggeredMessage message);
}
