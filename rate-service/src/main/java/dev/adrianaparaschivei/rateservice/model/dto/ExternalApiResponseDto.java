package dev.adrianaparaschivei.rateservice.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalApiResponseDto {
  private Status status;
  private Map<String, CryptoData> data;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Status {
    private String timestamp;
    @JsonProperty("error_code")
    private int errorCode;
    @JsonProperty("error_message")
    private String errorMessage;
   
  }

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class CryptoData {
    private Long id;
    private String name;
    private String symbol;
    private Quote quote;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Quote {
      @JsonProperty("USD")
      private UsdQuote usd;

      @Data
      @JsonIgnoreProperties(ignoreUnknown = true)
      public static class UsdQuote {
        private BigDecimal price;
        @JsonProperty("volume_24h")
        private BigDecimal volume24h;
        @JsonProperty("market_cap")
        private BigDecimal marketCap;
        @JsonProperty("last_updated")
        private String lastUpdated;
      }
    }
  }
}
