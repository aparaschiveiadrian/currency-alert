package dev.adrianaparaschivei.alertservice.repository;

import dev.adrianaparaschivei.alertservice.model.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertRepository extends JpaRepository<Alert, UUID> {
  List<Alert> findByUserId(UUID userId);
  List<Alert> findByUserIdAndActive(UUID userId, Boolean active);
  Page<Alert> findByUserId(UUID userId, Pageable pageable);
  List<Alert> findByAssetCodeAndActive(String assetCode, Boolean active);
}
