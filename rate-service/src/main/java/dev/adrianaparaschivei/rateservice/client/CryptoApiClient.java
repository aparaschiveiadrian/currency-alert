package dev.adrianaparaschivei.rateservice.client;

import dev.adrianaparaschivei.rateservice.model.dto.ExternalApiResponseDto;
import dev.adrianaparaschivei.rateservice.model.dto.GetCryptoPriceInfoResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CryptoApiClient {

  private final RestClient cryptoApiRestClient;

  public List<GetCryptoPriceInfoResponseDto> fetchPrices(List<String> symbols) {
    log.info("Fetching prices for {} cryptocurrencies from CoinMarketCap", symbols.size());

    try {
      String symbolsParam = String.join(",", symbols);

      ExternalApiResponseDto response = cryptoApiRestClient.get()
              .uri(uriBuilder -> uriBuilder
                      .path("/cryptocurrency/quotes/latest")
                      .queryParam("symbol", symbolsParam)
                      .queryParam("convert", "USD")
                      .build())
              .retrieve()
              .body(ExternalApiResponseDto.class);

      if (response == null || response.getData() == null || response.getData().isEmpty()) {
        log.warn("Empty response from CoinMarketCap API");
        return List.of();
      }

      if (response.getStatus() != null && response.getStatus().getErrorCode() != 0) {
        log.error("CoinMarketCap API error: {} - {}",
                response.getStatus().getErrorCode(),
                response.getStatus().getErrorMessage());
        return List.of();
      }

      List<GetCryptoPriceInfoResponseDto> prices = new ArrayList<>();

      response.getData().forEach((symbol, cryptoData) -> {
        // some return null or zero prices for inactive/migrated cryptos
        if (cryptoData.getQuote() != null &&
                cryptoData.getQuote().getUsd() != null &&
                cryptoData.getQuote().getUsd().getPrice() != null &&
                cryptoData.getQuote().getUsd().getPrice().compareTo(BigDecimal.ZERO) > 0) {

          GetCryptoPriceInfoResponseDto priceInfo = new GetCryptoPriceInfoResponseDto(
                  cryptoData.getSymbol(),
                  cryptoData.getName(),
                  cryptoData.getQuote().getUsd().getPrice()
          );

          prices.add(priceInfo);
        }
      });

      log.info("Successfully fetched {} valid prices from CoinMarketCap ({} total in response)",
              prices.size(), response.getData().size());

      int missing = response.getData().size() - prices.size();
      if (missing > 0) {
        log.warn("{} cryptocurrencies had NULL or invalid prices (inactive/migrated)", missing);
      }

      return prices;

    } catch (Exception e) {
      log.error("Failed to fetch prices from CoinMarketCap API: {}", e.getMessage(), e);
      return List.of();
    }
  }
}