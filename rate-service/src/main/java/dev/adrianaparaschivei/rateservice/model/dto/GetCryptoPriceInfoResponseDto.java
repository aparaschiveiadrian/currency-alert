package dev.adrianaparaschivei.rateservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetCryptoPriceInfoResponseDto {
  private String code;      // BTC, ETH
  private String name;      // Bitcoin, Ethereum
  private BigDecimal priceUsd;
}