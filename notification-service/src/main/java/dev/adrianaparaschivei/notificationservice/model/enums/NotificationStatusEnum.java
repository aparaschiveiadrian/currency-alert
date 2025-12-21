package dev.adrianaparaschivei.notificationservice.model.enums;

public enum NotificationStatusEnum {
  PENDING,    // waits for retry
  SENT,       // sent
  FAILED,     // all failed retries
  EXPIRED     // too old to retry
}