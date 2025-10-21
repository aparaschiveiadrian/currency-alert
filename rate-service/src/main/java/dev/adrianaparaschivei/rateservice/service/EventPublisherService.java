package dev.adrianaparaschivei.rateservice.service;

import dev.adrianaparaschivei.rateservice.model.event.CryptoPriceUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisherService {

  private static final String CRYPTO_PRICE_UPDATE_CHANNEL = "crypto:price:updates";

  private final RedisTemplate<String, Object> redisTemplate;

  public void publishPriceUpdate(CryptoPriceUpdatedEvent event) {
    try {
      log.info("Publishing crypto price update event: {} updates",
              event.getUpdates().size());

      redisTemplate.convertAndSend(CRYPTO_PRICE_UPDATE_CHANNEL, event);

      log.debug("Successfully published event with ID: {}", event.getEventId());
    } catch (Exception e) {
      log.error("Failed to publish crypto price update event", e);
    }
  }
}
