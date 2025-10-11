package dev.adrianaparaschivei.authservice.controller;

import dev.adrianaparaschivei.authservice.model.dto.AuthenticationResponseDto;
import dev.adrianaparaschivei.authservice.model.dto.LoginRequestDto;
import dev.adrianaparaschivei.authservice.model.dto.RegisterRequestDto;
import dev.adrianaparaschivei.authservice.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

  private final AuthenticationService authenticationService;

  @PostMapping("/register")
  public ResponseEntity<AuthenticationResponseDto> register(@Valid @RequestBody RegisterRequestDto request) {
    log.info("Received registration request for email: {}", request.email());
    AuthenticationResponseDto response = authenticationService.register(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PostMapping("/login")
  public ResponseEntity<AuthenticationResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
    log.info("Received login request for email: {}", request.email());
    AuthenticationResponseDto response = authenticationService.login(request);
    return ResponseEntity.ok(response);
  }
}
