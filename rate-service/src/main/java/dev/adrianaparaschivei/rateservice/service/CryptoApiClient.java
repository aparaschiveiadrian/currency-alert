package dev.adrianaparaschivei.rateservice.service;

import dev.adrianaparaschivei.rateservice.config.ExternalApiConfigProperties;
import dev.adrianaparaschivei.rateservice.model.dto.ExternalApiResponseDto;
import dev.adrianaparaschivei.rateservice.model.dto.GetCryptoPriceInfoResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

/**
 * API: GET /cryptocurrency/quotes/latest?symbol=BTC,ETH,SOL&convert=USD
 */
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
        if (cryptoData.getQuote() != null &&
                cryptoData.getQuote().getUsd() != null) {

          GetCryptoPriceInfoResponseDto priceInfo = new GetCryptoPriceInfoResponseDto(
                  cryptoData.getSymbol(),
                  cryptoData.getName(),
                  cryptoData.getQuote().getUsd().getPrice()
          );

          prices.add(priceInfo);
        }
      });

      log.info("Successfully fetched {} prices from CoinMarketCap", prices.size());
      return prices;
    } catch (Exception e) {
      log.error("Failed to fetch prices from CoinMarketCap API: {}", e.getMessage(), e);
      return List.of();
    }
  }
}
