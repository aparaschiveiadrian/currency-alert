package dev.adrianaparaschivei.alertservice.model.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CryptoPriceUpdatedEvent implements Serializable {

  private String eventId;
  private OffsetDateTime timestamp;
  private List<CryptoPriceUpdate> updates;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class CryptoPriceUpdate implements Serializable {
    private String assetId;
    private String assetCode;
    private String previousPrice;
    private String currentPrice;
  }
}