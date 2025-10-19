package dev.adrianaparaschivei.rateservice.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class RestClientConfig {

  private final ExternalApiConfigProperties apiProperties;

  @Bean
  RestClient restClient(RestClient.Builder builder) {
    return builder
            .baseUrl(apiProperties.getApiBaseUrl())
            .defaultHeader("x-cg-demo-api-key", apiProperties.getApiKey())
            .defaultHeader("Accept", "application/json")
            .build();
  }
}
