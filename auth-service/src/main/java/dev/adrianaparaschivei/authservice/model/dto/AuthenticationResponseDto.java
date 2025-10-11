package dev.adrianaparaschivei.authservice.model.dto;

import lombok.Builder;

@Builder
public record AuthenticationResponseDto(String token) {
}
