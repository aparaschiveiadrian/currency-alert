package dev.adrianaparaschivei.authservice.service;

import dev.adrianaparaschivei.authservice.model.entity.User;

public interface AuthenticationService {
  User register(User user);
  User login(String username, String password);
}
