package dev.adrianaparaschivei.notificationservice.model.entity;

import dev.adrianaparaschivei.notificationservice.model.enums.NotificationStatusEnum;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "pending_notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PendingNotification {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "alert_id", nullable = false)
  private UUID alertId;

  @Column(name = "user_email", nullable = false)
  private String userEmail;

  @Column(name = "asset_name", nullable = false)
  private String assetName;

  @Column(name = "target_rate", nullable = false, precision = 20, scale = 8)
  private BigDecimal targetRate;

  @Column(name = "direction", nullable = false, length = 10)
  private String direction;

  @Column(name = "triggered_at", nullable = false)
  private OffsetDateTime triggeredAt;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  @Builder.Default
  private NotificationStatusEnum status = NotificationStatusEnum.PENDING;

  @Column(name = "retry_count", nullable = false)
  @Builder.Default
  private Integer retryCount = 0;

  @Column(name = "max_retries", nullable = false)
  @Builder.Default
  private Integer maxRetries = 5;

  @Column(name = "next_retry_at", nullable = false)
  @Builder.Default
  private OffsetDateTime nextRetryAt = OffsetDateTime.now();

  @Column(name = "last_error", columnDefinition = "TEXT")
  private String lastError;

  @Column(name = "created_at", nullable = false, updatable = false)
  @Builder.Default
  private OffsetDateTime createdAt = OffsetDateTime.now();

  @Column(name = "updated_at", nullable = false)
  @Builder.Default
  private OffsetDateTime updatedAt = OffsetDateTime.now();

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = OffsetDateTime.now();
  }

  /* Formula: baseDelay * 2^retryCount (1min, 2min, 4min, 8min, 16min) */
  public void incrementRetryWithBackoff() {
    this.retryCount++;
    long delayMinutes = (long) Math.pow(2, this.retryCount);
    this.nextRetryAt = OffsetDateTime.now().plusMinutes(delayMinutes);
    this.updatedAt = OffsetDateTime.now();
  }

  public boolean hasRetriesLeft() {
    return this.retryCount < this.maxRetries;
  }
}