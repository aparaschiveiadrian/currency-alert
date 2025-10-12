package dev.adrianaparaschivei.alertservice.service.impl;

import dev.adrianaparaschivei.alertservice.exception.*;
import dev.adrianaparaschivei.alertservice.model.dto.AlertResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequestDto;
import dev.adrianaparaschivei.alertservice.model.dto.PagedAlertsResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.UpdateAlertRequestDto;
import dev.adrianaparaschivei.alertservice.model.entity.Alert;
import dev.adrianaparaschivei.alertservice.model.entity.CryptoAsset;
import dev.adrianaparaschivei.alertservice.model.entity.User;
import dev.adrianaparaschivei.alertservice.repository.AlertRepository;
import dev.adrianaparaschivei.alertservice.repository.CryptoAssetRepository;
import dev.adrianaparaschivei.alertservice.repository.UserRepository;
import dev.adrianaparaschivei.alertservice.service.AlertService;
import dev.adrianaparaschivei.jwtsecurity.util.SecurityUtils;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertServiceImpl implements AlertService {

  private final AlertRepository alertRepository;
  private final UserRepository userRepository;
  private final CryptoAssetRepository cryptoAssetRepository;
  private final EntityManager entityManager;

  @Override
  @Transactional
  public AlertResponseDto createAlert(CreateAlertRequestDto request) {
    String userEmail = getCurrentUserEmail();
    log.info("Creating alert for user: {} with asset: {}", userEmail, request.assetId());

    // Verify user exists
    User user = findUserByEmail(userEmail);

    // Verify crypto asset exists
    CryptoAsset asset = findCryptoAssetById(request.assetId());

    // Create and save alert
    Alert alert = buildAlert(user.getId(), request);
    Alert savedAlert = alertRepository.save(alert);
    //get created at and updated at for hibernate
    entityManager.flush();
    entityManager.refresh(savedAlert);

    log.info("Alert created successfully with ID: {} for user: {}", savedAlert.getId(), userEmail);

    return mapToResponseDto(savedAlert, user, asset);
  }

  @Override
  @Transactional
  public void deleteAlert(UUID alertId) {
    String userEmail = getCurrentUserEmail();
    log.info("Deleting alert with ID: {} for user: {}", alertId, userEmail);

    // Get user
    User user = findUserByEmail(userEmail);

    // Find alert
    Alert alert = alertRepository.findById(alertId)
            .orElseThrow(() -> new AlertNotFoundException("Alert not found: " + alertId));

    // Verify ownership (user can only delete their own alerts)
    if (!alert.getUserId().equals(user.getId())) {
      log.warn("User {} attempted to delete alert {} owned by user {}",
              userEmail, alertId, alert.getUserId());
      throw new UnauthorizedAccessException("You are not authorized to delete this alert");
    }

    // Delete alert
    alertRepository.delete(alert);
    log.info("Alert {} deleted successfully by user: {}", alertId, userEmail);
  }

  @Override
  @Transactional
  public AlertResponseDto getAlertById(UUID alertId) {
    String userEmail = getCurrentUserEmail();
    log.info("Fetching alert with ID: {} for user: {}", alertId, userEmail);

    // Get user
    User user = findUserByEmail(userEmail);

    // Find alert
    Alert alert = alertRepository.findById(alertId)
            .orElseThrow(() -> new AlertNotFoundException("Alert not found: " + alertId));

    // Verify ownership (user can only view their own alerts)
    if (!alert.getUserId().equals(user.getId())) {
      log.warn("User {} attempted to access alert {} owned by user {}",
              userEmail, alertId, alert.getUserId());
      throw new UnauthorizedAccessException("You are not authorized to view this alert");
    }

    // Get crypto asset info
    CryptoAsset asset = findCryptoAssetById(alert.getAssetId());

    log.info("Alert {} fetched successfully by user: {}", alertId, userEmail);

    return mapToResponseDto(alert, user, asset);
  }

  @Override
  @Transactional
  public PagedAlertsResponseDto getMyAlerts(int page, int size) {
    String userEmail = getCurrentUserEmail();
    log.info("Fetching alerts for user: {} (page: {}, size: {})", userEmail, page, size);

    // Get user
    User user = findUserByEmail(userEmail);

    // Create pageable
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

    // Get paginated alerts
    Page<Alert> alertPage = alertRepository.findByUserId(user.getId(), pageable);

    // Map to DTOs
    List<AlertResponseDto> alertDtos = alertPage.getContent().stream()
            .map(alert -> {
              CryptoAsset asset = findCryptoAssetById(alert.getAssetId());
              return mapToResponseDto(alert, user, asset);
            })
            .toList();

    log.info("Found {} alerts for user: {} (total: {})",
            alertDtos.size(), userEmail, alertPage.getTotalElements());

    return new PagedAlertsResponseDto(
            alertDtos,
            alertPage.getNumber(),
            alertPage.getTotalPages(),
            alertPage.getTotalElements(),
            alertPage.getSize(),
            alertPage.hasNext(),
            alertPage.hasPrevious()
    );
  }

  @Override
  @Transactional
  public AlertResponseDto updateAlert(UUID alertId, UpdateAlertRequestDto request) {
    String userEmail = getCurrentUserEmail();
    log.info("Updating alert with ID: {} for user: {}", alertId, userEmail);

    // Get user
    User user = findUserByEmail(userEmail);

    // Find alert
    Alert alert = alertRepository.findById(alertId)
            .orElseThrow(() -> new AlertNotFoundException("Alert not found: " + alertId));

    // Verify ownership
    if (!alert.getUserId().equals(user.getId())) {
      log.warn("User {} attempted to update alert {} owned by user {}",
              userEmail, alertId, alert.getUserId());
      throw new UnauthorizedAccessException("You are not authorized to update this alert");
    }

    // Verify alert is active
    if (!alert.getActive()) {
      throw new AlertInactiveException("Cannot update inactive alert. Alert ID: " + alertId);
    }

    // Update fields
    alert.setTargetRate(request.targetRate());
    alert.setDirection(request.direction());

    // Save and refresh
    Alert updatedAlert = alertRepository.save(alert);
    entityManager.flush();
    entityManager.refresh(updatedAlert);

    // Get crypto asset info
    CryptoAsset asset = findCryptoAssetById(updatedAlert.getAssetId());

    log.info("Alert {} updated successfully by user: {}", alertId, userEmail);

    return mapToResponseDto(updatedAlert, user, asset);
  }

  private String getCurrentUserEmail() {
    return SecurityUtils.getCurrentUsername()
            .orElseThrow(() -> new UserUnauthenticatedException("User not authenticated"));
  }

  private User findUserByEmail(String email) {
    return userRepository.findByEmail(email)
            .orElseThrow(() -> new UserNotFoundException("User not found: " + email));
  }

  private CryptoAsset findCryptoAssetById(UUID assetId) {
    return cryptoAssetRepository.findById(assetId)
            .orElseThrow(() -> new CryptoAssetNotFoundException("Crypto asset not found: " + assetId));
  }

  private Alert buildAlert(UUID userId, CreateAlertRequestDto request) {
    return Alert.builder()
            .userId(userId)
            .assetId(request.assetId())
            .targetRate(request.targetRate())
            .direction(request.direction())
            .active(true)
            .build();
  }

  private AlertResponseDto mapToResponseDto(Alert alert, User user, CryptoAsset asset) {
    return new AlertResponseDto(
            alert.getId(),
            user.getEmail(),
            asset.getCode(),
            asset.getName(),
            alert.getTargetRate(),
            alert.getDirection(),
            alert.getActive(),
            alert.getCreatedAt(),
            alert.getUpdatedAt(),
            alert.getTriggeredAt()
    );
  }
}
