package dev.adrianaparaschivei.alertservice.service;

import dev.adrianaparaschivei.alertservice.model.dto.AlertResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequestDto;

public interface AlertService {
  AlertResponseDto createAlert(CreateAlertRequestDto request);
}