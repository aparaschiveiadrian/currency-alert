package dev.adrianaparaschivei.rateservice.service;

import dev.adrianaparaschivei.rateservice.config.ExternalApiConfigProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class CryptoApiClient {

  private final RestClient cryptoApiRestClient;
}
