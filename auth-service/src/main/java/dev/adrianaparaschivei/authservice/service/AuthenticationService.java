package dev.adrianaparaschivei.authservice.service;

import dev.adrianaparaschivei.authservice.model.dto.AuthenticationResponseDto;
import dev.adrianaparaschivei.authservice.model.dto.LoginRequestDto;
import dev.adrianaparaschivei.authservice.model.dto.RegisterRequestDto;

public interface AuthenticationService {
  AuthenticationResponseDto register(RegisterRequestDto request);
  AuthenticationResponseDto login(LoginRequestDto request);
}
