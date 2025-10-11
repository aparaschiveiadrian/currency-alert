package dev.adrianaparaschivei.authservice.service;

public interface JwtService {
  String extractEmail(String token);
}
