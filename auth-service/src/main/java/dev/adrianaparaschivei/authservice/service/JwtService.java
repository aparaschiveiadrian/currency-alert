package dev.adrianaparaschivei.authservice.service;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;

public interface JwtService {
  String extractEmail(String token);

  public String generateToken(UserDetails userDetails);

  public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails);

  public boolean isTokenValid(String token, UserDetails userDetails);
}
