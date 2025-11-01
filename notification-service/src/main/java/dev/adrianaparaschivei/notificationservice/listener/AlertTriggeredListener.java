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
    
    try {
      log.info("Received alert triggered message for alertId: {}, userEmail: {}", 
              message.getAlertId(), message.getUserEmail());
      
      // Trimite email-ul
      emailNotificationService.sendAlertNotification(message);
      
      // Acknowledge mesajul (confirmă că a fost procesat cu succes)
      channel.basicAck(deliveryTag, false);
      
      log.info("Successfully processed alert notification for alertId: {}", message.getAlertId());
      
    } catch (Exception e) {
      log.error("Failed to process alert notification for alertId: {}", 
              message.getAlertId(), e);
      
      // Negative acknowledgment cu requeue
      // Mesajul va fi pus înapoi în queue pentru retry
      try {
        channel.basicNack(deliveryTag, false, true);
      } catch (Exception nackException) {
        log.error("Failed to NACK message", nackException);
      }
    }
  }
}
