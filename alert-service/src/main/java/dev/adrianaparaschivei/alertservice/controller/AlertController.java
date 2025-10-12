package dev.adrianaparaschivei.alertservice.controller;

import dev.adrianaparaschivei.alertservice.model.dto.AlertResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequestDto;
import dev.adrianaparaschivei.alertservice.service.AlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/alerts")
public class AlertController {

  private final AlertService alertService;

  @PostMapping
  public ResponseEntity<AlertResponseDto> createAlert(@Valid @RequestBody CreateAlertRequestDto request) {
    AlertResponseDto response = alertService.createAlert(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}
