package dev.adrianaparaschivei.alertservice.service.impl;

import dev.adrianaparaschivei.alertservice.exception.CryptoAssetNotFoundException;
import dev.adrianaparaschivei.alertservice.exception.UserNotFoundException;
import dev.adrianaparaschivei.alertservice.exception.UserUnauthenticatedException;
import dev.adrianaparaschivei.alertservice.model.dto.AlertResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequestDto;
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
import org.springframework.stereotype.Service;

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
