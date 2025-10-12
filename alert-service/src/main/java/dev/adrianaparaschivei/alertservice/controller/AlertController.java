package dev.adrianaparaschivei.alertservice.controller;

import dev.adrianaparaschivei.alertservice.model.dto.AlertResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequestDto;
import dev.adrianaparaschivei.alertservice.model.dto.PagedAlertsResponseDto;
import dev.adrianaparaschivei.alertservice.model.dto.UpdateAlertRequestDto;
import dev.adrianaparaschivei.alertservice.service.AlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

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

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteAlert(@PathVariable UUID id) {
    alertService.deleteAlert(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}")
  public ResponseEntity<AlertResponseDto> getAlertById(@PathVariable UUID id) {
    AlertResponseDto response = alertService.getAlertById(id);
    return ResponseEntity.ok(response);
  }

  @GetMapping
  public ResponseEntity<PagedAlertsResponseDto> getMyAlerts(
          @RequestParam(defaultValue = "0") int page,
          @RequestParam(defaultValue = "10") int size
  ) {
    PagedAlertsResponseDto response = alertService.getMyAlerts(page, size);
    return ResponseEntity.ok(response);
  }

  @PatchMapping("/{id}")
  public ResponseEntity<AlertResponseDto> updateAlert(
          @PathVariable UUID id,
          @Valid @RequestBody UpdateAlertRequestDto request
  ) {
    AlertResponseDto response = alertService.updateAlert(id, request);
    return ResponseEntity.ok(response);
  }
}
