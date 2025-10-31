package dev.adrianaparaschivei.alertservice.service.impl;

import dev.adrianaparaschivei.alertservice.config.RabbitmqProperties;
import dev.adrianaparaschivei.alertservice.model.event.AlertTriggeredMessage;
import dev.adrianaparaschivei.alertservice.service.AlertNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertNotificationServiceImpl implements AlertNotificationService {
  private final RabbitTemplate rabbitTemplate;
  private final RabbitmqProperties rabbitmqProperties;

  @Override
  public void publishAlertTriggered(AlertTriggeredMessage message) {
    try {
      log.info("Publishing alert triggered message for alertId: {}", message.alertId());

      // convert to JSON
      rabbitTemplate.convertAndSend(
              rabbitmqProperties.getExchange().getAlertTriggered(),
              rabbitmqProperties.getRoutingKey().getAlertTriggered(),
              message
      );

      log.info("Successfully published alert triggered message for alertId: {}", message.alertId());

    } catch (Exception e) {
      log.error("Failed to publish alert triggered message for alertId: {}",
              message.alertId(), e);
    }
  }
}
