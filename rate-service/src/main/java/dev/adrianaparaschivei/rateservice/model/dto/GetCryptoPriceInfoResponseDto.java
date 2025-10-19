package dev.adrianaparaschivei.rateservice.model.dto;
import java.math.BigDecimal;

public record GetCryptoPriceInfoResponseDto(
        String code,      // BTC, ETH
        String name,      // Bitcoin, Ethereum
        BigDecimal priceUsd) {
}