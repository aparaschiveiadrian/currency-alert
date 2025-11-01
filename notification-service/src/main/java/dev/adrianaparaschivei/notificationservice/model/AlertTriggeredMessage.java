package dev.adrianaparaschivei.notificationservice.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertTriggeredMessage {

  @JsonProperty("alertId")
  private UUID alertId;

  @JsonProperty("userEmail")
  private String userEmail;

  @JsonProperty("assetName")
  private String assetName;

  @JsonProperty("targetRate")
  private BigDecimal targetRate;

  @JsonProperty("direction")
  private String direction;

  @JsonProperty("triggeredAt")
  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
  private OffsetDateTime triggeredAt;

  @JsonProperty("createdAt")
  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
  private OffsetDateTime createdAt;
}