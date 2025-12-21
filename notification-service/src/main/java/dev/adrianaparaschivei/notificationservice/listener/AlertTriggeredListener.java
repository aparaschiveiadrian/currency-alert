package dev.adrianaparaschivei.notificationservice.listener;

import com.rabbitmq.client.Channel;
import dev.adrianaparaschivei.notificationservice.model.AlertTriggeredMessage;
import dev.adrianaparaschivei.notificationservice.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertTriggeredListener {

  private final EmailNotificationService emailNotificationService;

  @RabbitListener(queues = "${rabbitmq.queue.alert-triggered}")
  public void handleAlertTriggered(
          @Payload AlertTriggeredMessage message,
          Channel channel,
          @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {

    log.info("Received alert triggered message: alertId={}, userEmail={}",
            message.getAlertId(), message.getUserEmail());

    try {
      emailNotificationService.sendAlertNotification(message);

    } catch (Exception e) {
      log.error("Unexpected error processing notification for alertId={}: {}",
              message.getAlertId(), e.getMessage(), e);
    } finally {
      safeAck(channel, deliveryTag, message);
    }
  }

  private void safeAck(Channel channel, long deliveryTag, AlertTriggeredMessage message) {
    try {
      channel.basicAck(deliveryTag, false);
      log.debug("Message ACK'd for alertId={}", message.getAlertId());
    } catch (Exception e) {
      log.error("Failed to ACK message for alertId={}: {}",
              message.getAlertId(), e.getMessage());
    }
  }
}