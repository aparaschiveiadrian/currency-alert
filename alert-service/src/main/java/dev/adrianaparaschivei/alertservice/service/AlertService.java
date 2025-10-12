package dev.adrianaparaschivei.alertservice.service;

import dev.adrianaparaschivei.alertservice.model.dto.AlertResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequestDto;

import java.util.UUID;

public interface AlertService {
  AlertResponseDto createAlert(CreateAlertRequestDto request);
  AlertResponseDto getAlertById(UUID alertId);
  void deleteAlert(UUID alertId);
}