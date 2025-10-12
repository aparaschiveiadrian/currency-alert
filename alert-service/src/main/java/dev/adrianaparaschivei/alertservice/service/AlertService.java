package dev.adrianaparaschivei.alertservice.service;

import dev.adrianaparaschivei.alertservice.model.dto.AlertResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequestDto;

import java.util.UUID;

public interface AlertService {
  AlertResponseDto createAlert(CreateAlertRequestDto request);
  void deleteAlert(UUID alertId);
}