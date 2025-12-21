package dev.adrianaparaschivei.notificationservice.service;

import dev.adrianaparaschivei.notificationservice.model.entity.PendingNotification;
import dev.adrianaparaschivei.notificationservice.service.impl.EmailNotificationServiceImpl;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationRetryScheduler {

  private final PendingNotificationService pendingNotificationService;
  private final EmailNotificationServiceImpl emailNotificationService;
  private final CircuitBreakerRegistry circuitBreakerRegistry;

  @Value("${notification.retry.batch-size:10}")
  private int batchSize;

  @Scheduled(fixedDelayString = "${notification.retry.interval-ms:300000}")
  public void retryPendingNotifications() {
    CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("emailService");

    if (cb.getState() == CircuitBreaker.State.OPEN) {
      log.debug("Circuit breaker is OPEN, skipping retry cycle");
      return;
    }

    List<PendingNotification> pendingList = pendingNotificationService.findReadyForRetry(batchSize);

    if (pendingList.isEmpty()) {
      log.debug("No pending notifications ready for retry");
      return;
    }

    log.info("Starting retry cycle: {} notifications to process", pendingList.size());

    int successCount = 0;
    int failCount = 0;

    for (PendingNotification pending : pendingList) {
      try {
        emailNotificationService.retryPendingNotification(pending);
        successCount++;

        if (cb.getState() == CircuitBreaker.State.OPEN) {
          log.warn("Circuit opened during retry, stopping batch");
          break;
        }
      } catch (Exception e) {
        failCount++;
        log.debug("Retry failed for notification id={}", pending.getId());
      }
    }

    log.info("Retry cycle completed: {} success, {} failed", successCount, failCount);
  }

  @Scheduled(fixedRate = 1000 * 60 * 5)
  public void logStats() {
    var stats = pendingNotificationService.getStats();

    log.info("Pending notifications stats: pending={}, sent={}, failed={}",
            stats.pending(), stats.sent(), stats.failed());

    if (stats.pending() > 100) {
      log.warn("HIGH PENDING COUNT: {} notifications waiting for retry!", stats.pending());
    }
  }
}