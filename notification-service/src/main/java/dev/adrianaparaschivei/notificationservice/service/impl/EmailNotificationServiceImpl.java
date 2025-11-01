package dev.adrianaparaschivei.notificationservice.service.impl;

import dev.adrianaparaschivei.notificationservice.model.AlertTriggeredMessage;
import dev.adrianaparaschivei.notificationservice.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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

  @Override
  public void sendAlertNotification(AlertTriggeredMessage message) {
    try {
      SimpleMailMessage mailMessage = new SimpleMailMessage();
      mailMessage.setFrom(fromEmail);
      mailMessage.setTo(message.getUserEmail());
      mailMessage.setSubject(emailSubject);
      mailMessage.setText(buildEmailBody(message));
    mailSender.send(mailMessage);
    log.info("Alert notification email sent to {}", message.getUserEmail());
  } catch(Exception e) {
      log.error("Failed to send alert notification email to {}: {}", message.getUserEmail(), e.getMessage());
    }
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
            message.getDirection(),
        message.getTargetRate(),
        message.getAssetName(),
        message.getTargetRate(),
        message.getDirection(),
        message.getTriggeredAt()
    );
  }
}
