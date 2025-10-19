package dev.adrianaparaschivei.rateservice.service;

import dev.adrianaparaschivei.rateservice.client.CryptoApiClient;
import dev.adrianaparaschivei.rateservice.model.dto.GetCryptoPriceInfoResponseDto;
import dev.adrianaparaschivei.rateservice.model.entity.CryptoAsset;
import dev.adrianaparaschivei.rateservice.repository.CryptoAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateService {

  private final CryptoAssetRepository cryptoAssetRepository;
  private final CryptoApiClient cryptoApiClient;

  @Scheduled(initialDelay = 60 * 1000, fixedDelay = 5 * 60 * 1000)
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

      for (GetCryptoPriceInfoResponseDto priceInfo : priceInfos) {
        CryptoAsset asset = cryptoAssetRepository.findByCode(priceInfo.code())
                .orElse(null);

        if (asset != null) {
          asset.setPriceUsd(priceInfo.priceUsd());
          asset.setUpdatedAt(OffsetDateTime.now());
          cryptoAssetRepository.save(asset);

          log.debug("Updated {}: ${}", asset.getCode(), priceInfo.priceUsd());
        } else {
          log.warn("Crypto asset not found in DB: {}", priceInfo.code());
        }
      }
    } catch (Exception e) {
      log.error("Error updating crypto rates: {}", e.getMessage(), e);
    }
  }
}
