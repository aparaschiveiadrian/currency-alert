package dev.adrianaparaschivei.alertservice.service;

import dev.adrianaparaschivei.alertservice.model.dto.AlertResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequestDto;
import dev.adrianaparaschivei.alertservice.model.dto.PagedAlertsResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.UpdateAlertRequestDto;

import java.util.UUID;

public interface AlertService {
  AlertResponseDto createAlert(CreateAlertRequestDto request);
  AlertResponseDto getAlertById(UUID alertId);
  PagedAlertsResponseDto getMyAlerts(int page, int size);
  AlertResponseDto updateAlert(UUID alertId, UpdateAlertRequestDto request);
  void deleteAlert(UUID alertId);
}