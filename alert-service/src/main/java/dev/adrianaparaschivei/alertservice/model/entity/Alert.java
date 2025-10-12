package dev.adrianaparaschivei.alertservice.model.entity;

import dev.adrianaparaschivei.alertservice.model.enums.DirectionEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.domain.ScrollPosition;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alert {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(name = "asset_id", nullable = false)
  private UUID assetId;

  @Column(name = "target_rate", nullable = false, precision = 20, scale = 8)
  private BigDecimal targetRate;

  @Enumerated(EnumType.STRING)
  @Column(name = "direction", nullable = false, columnDefinition = "direction_type")
  private DirectionEnum direction;

  @Column(name = "active", nullable = false)
  @Builder.Default
  private Boolean active = true;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  @Column(name = "triggered_at")
  private OffsetDateTime triggeredAt;
}
