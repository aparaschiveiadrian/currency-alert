package dev.adrianaparaschivei.rateservice.main.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "crypto")
@Data
public class ExternalApiConfigProperties {
  private String apiBaseUrl;
  private String apiKey;
  private String updateInterval;
}
