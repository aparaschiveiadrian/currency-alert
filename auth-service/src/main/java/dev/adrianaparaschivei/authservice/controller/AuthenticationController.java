package dev.adrianaparaschivei.authservice.controller;

import dev.adrianaparaschivei.authservice.model.dto.AuthenticationResponseDto;
import dev.adrianaparaschivei.authservice.model.dto.LoginRequestDto;
import dev.adrianaparaschivei.authservice.model.dto.RegisterRequestDto;
import dev.adrianaparaschivei.authservice.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

  private final AuthenticationService authenticationService;

  @PostMapping
  public ResponseEntity<AuthenticationResponseDto> register(@RequestBody RegisterRequestDto request) {
    return ResponseEntity.ok(authenticationService.register(request));
  }

  @PostMapping
  public ResponseEntity<AuthenticationResponseDto> login(@RequestBody LoginRequestDto request) {
    return ResponseEntity.ok(authenticationService.login(request));
  }
}
