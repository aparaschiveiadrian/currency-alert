package dev.adrianaparaschivei.alertservice.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import dev.adrianaparaschivei.alertservice.model.event.CryptoPriceUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CryptoPriceUpdateListener implements MessageListener {

  private final AlertCheckService alertCheckService;
  private final ObjectMapper objectMapper;

  @Override
  public void onMessage(Message message, byte[] pattern) {
    try {
      // deserialize
      String messageBody = new String(message.getBody());
      CryptoPriceUpdatedEvent event = objectMapper.readValue(
              messageBody, CryptoPriceUpdatedEvent.class);

      log.info("Received crypto price update event: {} with {} updates",
              event.getEventId(),
              event.getUpdates().size());

      // process event
      alertCheckService.checkAlertsForPriceUpdates(event);

    } catch (Exception e) {
      log.error("Error processing crypto price update event", e);
    }
  }
}