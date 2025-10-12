package dev.adrianaparaschivei.alertservice.model.dto;

import dev.adrianaparaschivei.alertservice.model.enums.DirectionEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateAlertRequestDto(
        @NotNull(message = "Target rate is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Target rate must be greater than 0")
        BigDecimal targetRate,

        @NotNull(message = "Direction is required")
        DirectionEnum direction
) {
}