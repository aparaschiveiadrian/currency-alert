package dev.adrianaparaschivei.rateservice.model.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CryptoAssetResponseDto(
        UUID id,
        String code,
        String name,
        BigDecimal priceUsd,
        OffsetDateTime lastUpdated) {
}
