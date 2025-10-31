package dev.adrianaparaschivei.alertservice.service.impl;

import dev.adrianaparaschivei.alertservice.model.entity.Alert;
import dev.adrianaparaschivei.alertservice.model.entity.CryptoAsset;
import dev.adrianaparaschivei.alertservice.model.entity.User;
import dev.adrianaparaschivei.alertservice.model.enums.DirectionEnum;
import dev.adrianaparaschivei.alertservice.model.event.AlertTriggeredMessage;
import dev.adrianaparaschivei.alertservice.model.event.CryptoPriceUpdatedEvent;
import dev.adrianaparaschivei.alertservice.repository.AlertRepository;
import dev.adrianaparaschivei.alertservice.repository.CryptoAssetRepository;
import dev.adrianaparaschivei.alertservice.repository.UserRepository;
import dev.adrianaparaschivei.alertservice.service.AlertCheckService;
import dev.adrianaparaschivei.alertservice.service.AlertNotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertCheckServiceImpl implements AlertCheckService {

  private final AlertRepository alertRepository;
  private final UserRepository userRepository; //for finding user
  private final CryptoAssetRepository cryptoAssetRepository; //for finding crypto asset
  private final AlertNotificationService alertNotificationService;

  @Override
  @Transactional
  public void checkAlertsForPriceUpdates(CryptoPriceUpdatedEvent event) {
    log.info("Checking alerts for {} crypto assets", event.getUpdates().size());

    int triggeredCount = 0;

    for (CryptoPriceUpdatedEvent.CryptoPriceUpdate update : event.getUpdates()) {
      try {
        UUID assetId = UUID.fromString(update.getAssetId());
        BigDecimal currentPrice = new BigDecimal(update.getCurrentPrice());

        List<Alert> activeAlerts = alertRepository
                .findByAssetIdAndActiveTrue(assetId);

        log.debug("Found {} active alerts for {} (current price: ${})",
                activeAlerts.size(),
                update.getAssetCode(),
                currentPrice);

        for (Alert alert : activeAlerts) {
          if (shouldTriggerAlert(alert, currentPrice)) {
            triggerAlert(alert, currentPrice, update.getAssetCode());
            triggeredCount++;
          }
        }

      } catch (Exception e) {
        log.error("Error checking alerts for asset {}",
                update.getAssetCode(), e);
      }
    }

    log.info("Triggered {} alerts from event {}", triggeredCount, event.getEventId());
  }

  private boolean shouldTriggerAlert(Alert alert, BigDecimal currentPrice) {
    if (alert.getDirection() == DirectionEnum.ABOVE) {
      return currentPrice.compareTo(alert.getTargetRate()) >= 0;
    } else {
      return currentPrice.compareTo(alert.getTargetRate()) <= 0;
    }
  }

  private void triggerAlert(Alert alert, BigDecimal currentPrice, String assetCode) {
    log.info("ALERT TRIGGERED! Asset: {}, Target: ${}, Current: ${}, Direction: {}",
            assetCode,
            alert.getTargetRate(),
            currentPrice,
            alert.getDirection());

    alert.setTriggeredAt(OffsetDateTime.now());
    alert.setActive(false); //deactivate
    alertRepository.save(alert);

    //TO DO: rabbit mq notification
    try {
      User user = userRepository.findById(alert.getUserId())
              .orElseThrow(() -> new RuntimeException("User not found: " + alert.getUserId())); //TO DO exception handling

      CryptoAsset asset = cryptoAssetRepository.findById(alert.getAssetId())
              .orElseThrow(() -> new RuntimeException("CryptoAsset not found: " + alert.getAssetId()));

      AlertTriggeredMessage message = AlertTriggeredMessage.builder()
              .alertId(alert.getId())
              .userEmail(user.getEmail())
              .assetName(asset.getName())
              .targetRate(alert.getTargetRate())
              .direction(alert.getDirection().name())
              .triggeredAt(alert.getTriggeredAt())
              .createdAt(alert.getCreatedAt())
              .build();
      log.info("Publishing alert notification for alertId: {}, with userEmail: {}", alert.getId(), user.getEmail());
      alertNotificationService.publishAlertTriggered(message);
    } catch (Exception e) {
      log.error("Failed to publish alert notification for alertId: {}", alert.getId(), e);
    }
  }
}

