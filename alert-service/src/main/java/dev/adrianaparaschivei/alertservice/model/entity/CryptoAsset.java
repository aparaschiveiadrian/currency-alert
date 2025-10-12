package dev.adrianaparaschivei.alertservice.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "crypto_assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CryptoAsset {

  @Id
  private UUID id;

  @Column(nullable = false, unique = true, length = 15)
  private String code;

  @Column(nullable = false, unique = true, length = 100)
  private String name;

  @Column(name = "price_usd", nullable = false, precision = 20, scale = 8)
  private BigDecimal priceUsd;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;
}