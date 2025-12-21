package dev.adrianaparaschivei.notificationservice.service.impl;

import dev.adrianaparaschivei.notificationservice.model.AlertTriggeredMessage;
import dev.adrianaparaschivei.notificationservice.model.entity.PendingNotification;
import dev.adrianaparaschivei.notificationservice.service.EmailNotificationService;
import dev.adrianaparaschivei.notificationservice.service.PendingNotificationService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailNotificationServiceImpl implements EmailNotificationService {

  @Value("${mail.from}")
  private String fromEmail;

  @Value("${mail.subject.alert-triggered}")
  private String emailSubject;

  private final JavaMailSender mailSender;
  private final PendingNotificationService pendingNotificationService;

  /**
   * FLOW:
   * 1. Circuit CLOSED → sends email
   * 2. Circuit OPEN → fallback save in DB for retry
   * 3. Circuit HALF_OPEN → tries some test mails to check if SMTP is back
   */
  @Override
  @CircuitBreaker(name = "emailService", fallbackMethod = "sendAlertNotificationFallback")
  public void sendAlertNotification(AlertTriggeredMessage message) {
    log.info("Attempting to send email notification: alertId={}, userEmail={}",
            message.getAlertId(), message.getUserEmail());

    doSendEmail(message);

    log.info("Email notification sent successfully: alertId={}", message.getAlertId());
  }

  @CircuitBreaker(name = "emailService", fallbackMethod = "retryNotificationFallback")
  public void retryPendingNotification(PendingNotification pending) {
    log.info("Retrying pending notification: id={}, attempt={}",
            pending.getId(), pending.getRetryCount() + 1);

    AlertTriggeredMessage message = toAlertTriggeredMessage(pending);
    doSendEmail(message);

    pendingNotificationService.markAsSent(pending);
    log.info("Pending notification sent successfully: id={}", pending.getId());
  }

  private void doSendEmail(AlertTriggeredMessage message) {
    SimpleMailMessage mailMessage = new SimpleMailMessage();
    mailMessage.setFrom(fromEmail);
    mailMessage.setTo(message.getUserEmail());
    mailMessage.setSubject(emailSubject);
    mailMessage.setText(buildEmailBody(message));

    mailSender.send(mailMessage);
  }

  private void sendAlertNotificationFallback(AlertTriggeredMessage message, Exception ex) {
    String errorMessage = extractErrorMessage(ex);

    log.warn("Circuit breaker fallback triggered for alertId={}: {}",
            message.getAlertId(), errorMessage);

    pendingNotificationService.saveForRetry(message, errorMessage);
  }

  /**
   * FALLBACK
   */
  private void retryNotificationFallback(PendingNotification pending, Exception ex) {
    String errorMessage = extractErrorMessage(ex);

    log.warn("Retry fallback triggered for pendingId={}: {}",
            pending.getId(), errorMessage);

    pendingNotificationService.recordRetryFailure(pending, errorMessage);
  }

  private String extractErrorMessage(Exception ex) {
    if (ex instanceof CallNotPermittedException) {
      return "Circuit breaker is OPEN - SMTP service unavailable";
    } else if (ex instanceof MailException) {
      return "Mail sending failed: " + ex.getMessage();
    } else {
      return "Unexpected error: " + ex.getMessage();
    }
  }

  private AlertTriggeredMessage toAlertTriggeredMessage(PendingNotification pending) {
    AlertTriggeredMessage message = new AlertTriggeredMessage();
    message.setAlertId(pending.getAlertId());
    message.setUserEmail(pending.getUserEmail());
    message.setAssetName(pending.getAssetName());
    message.setTargetRate(pending.getTargetRate());
    message.setDirection(pending.getDirection());
    message.setTriggeredAt(pending.getTriggeredAt());
    return message;
  }

  private String buildEmailBody(AlertTriggeredMessage message) {
    String directionText = message.getDirection().equalsIgnoreCase("ABOVE") ? "above" : "below";

    return String.format(
            "Hello,\n\n"
                    + "Your alert for %s has been triggered.\n"
                    + "The current price has gone %s your target rate of %s.\n\n"
                    + "Alert Details:\n"
                    + "Asset: %s\n"
                    + "Target Rate: %s\n"
                    + "Direction: %s\n"
                    + "Triggered At: %s\n\n"
                    + "Thank you for using our service.",
            message.getAssetName(),
            directionText,
            message.getTargetRate(),
            message.getAssetName(),
            message.getTargetRate(),
            message.getDirection(),
            message.getTriggeredAt()
    );
  }
}