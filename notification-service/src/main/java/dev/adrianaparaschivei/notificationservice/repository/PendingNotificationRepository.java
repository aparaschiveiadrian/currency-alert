package dev.adrianaparaschivei.notificationservice.repository;

import dev.adrianaparaschivei.notificationservice.model.entity.PendingNotification;
import dev.adrianaparaschivei.notificationservice.model.enums.NotificationStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PendingNotificationRepository extends JpaRepository<PendingNotification, UUID> {


  @Query("""
        SELECT pn FROM PendingNotification pn
        WHERE pn.status = 'PENDING'
        AND pn.nextRetryAt <= :now
        ORDER BY pn.nextRetryAt ASC
        LIMIT :limit
        """)
  List<PendingNotification> findReadyForRetry(
          @Param("now") OffsetDateTime now,
          @Param("limit") int limit
  );

  long countByStatus(NotificationStatusEnum status);

  List<PendingNotification> findByUserEmailOrderByCreatedAtDesc(String userEmail);
}