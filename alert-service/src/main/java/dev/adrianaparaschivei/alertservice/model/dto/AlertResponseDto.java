package dev.adrianaparaschivei.alertservice.model.dto;

import dev.adrianaparaschivei.alertservice.model.enums.DirectionEnum;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AlertResponseDto(UUID id, String email, String cryptoSymbol, String cryptoName, BigDecimal targetRate,
                               DirectionEnum direction, boolean active, LocalDateTime createdAt,
                               LocalDateTime updatedAt, LocalDateTime triggeredAt) {
}
