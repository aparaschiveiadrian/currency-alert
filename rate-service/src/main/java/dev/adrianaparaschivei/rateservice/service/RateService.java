package dev.adrianaparaschivei.rateservice.service;

import dev.adrianaparaschivei.rateservice.client.CryptoApiClient;
import dev.adrianaparaschivei.rateservice.model.dto.GetCryptoPriceInfoResponseDto;
import dev.adrianaparaschivei.rateservice.model.entity.CryptoAsset;
import dev.adrianaparaschivei.rateservice.model.event.CryptoPriceUpdatedEvent;
import dev.adrianaparaschivei.rateservice.repository.CryptoAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateService {

  private final CryptoAssetRepository cryptoAssetRepository;
  private final CryptoApiClient cryptoApiClient;
  private final EventPublisherService eventPublisherService;

  @Scheduled(initialDelay = 60 * 1000, fixedDelay = 1 * 60 * 1000)
  public void updateCryptoRates() {
    List<String> symbols = cryptoAssetRepository.findAllCodes();

    if (symbols.isEmpty()) {
      log.warn("No crypto assets found in database");
      return;
    }

    log.info("Found {} crypto assets to update: {}", symbols.size(), symbols);
    try {
      List<GetCryptoPriceInfoResponseDto> priceInfos = cryptoApiClient.fetchPrices(symbols);

      if (priceInfos.isEmpty()) {
        log.warn("No prices fetched from API, skipping update");
        return;
      }

      List<CryptoPriceUpdatedEvent.CryptoPriceUpdate> updates = new ArrayList<>();

      for (GetCryptoPriceInfoResponseDto priceInfo : priceInfos) {
        CryptoAsset asset = cryptoAssetRepository.findByCode(priceInfo.code())
                .orElse(null);

        if (asset != null) {
          BigDecimal oldPrice = asset.getPriceUsd();
          BigDecimal newPrice = priceInfo.priceUsd();
          //db update
          asset.setPriceUsd(newPrice);
          asset.setUpdatedAt(OffsetDateTime.now());
          cryptoAssetRepository.save(asset);
          //event info
          updates.add(CryptoPriceUpdatedEvent.CryptoPriceUpdate.builder()
                  .assetId(asset.getId().toString())
                  .assetCode(asset.getCode())
                  .previousPrice(oldPrice != null ? oldPrice.toString() : null)
                  .currentPrice(newPrice.toString())
                  .build());

          log.debug("Updated {}: ${} -> ${}", asset.getCode(), oldPrice, newPrice);
        } else {
          log.warn("Crypto asset not found in DB: {}", priceInfo.code());
        }
      }
      if (!updates.isEmpty()) {
        CryptoPriceUpdatedEvent event = CryptoPriceUpdatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .timestamp(OffsetDateTime.now())
                .updates(updates)
                .build();

        eventPublisherService.publishPriceUpdate(event);

        log.info("Successfully updated {} crypto prices and published event",
                updates.size());
      }
    } catch (Exception e) {
      log.error("Error updating crypto rates: {}", e.getMessage(), e);
    }
  }
}
