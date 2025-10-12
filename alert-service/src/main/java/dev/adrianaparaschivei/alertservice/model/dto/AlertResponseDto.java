package dev.adrianaparaschivei.alertservice.model.dto;

import dev.adrianaparaschivei.alertservice.model.enums.DirectionEnum;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AlertResponseDto(UUID id, String email, String cryptoSymbol, String cryptoName, BigDecimal targetRate,
                               DirectionEnum direction, boolean active, OffsetDateTime createdAt,
                               OffsetDateTime updatedAt, OffsetDateTime triggeredAt) {
}
