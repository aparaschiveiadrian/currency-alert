package dev.adrianaparaschivei.authservice.service.impl;

import dev.adrianaparaschivei.authservice.exception.UserEmailNotFoundException;
import dev.adrianaparaschivei.authservice.model.dto.AuthenticationResponseDto;
import dev.adrianaparaschivei.authservice.model.dto.LoginRequestDto;
import dev.adrianaparaschivei.authservice.model.dto.RegisterRequestDto;
import dev.adrianaparaschivei.authservice.model.entity.User;
import dev.adrianaparaschivei.authservice.model.enums.Role;
import dev.adrianaparaschivei.authservice.repository.UserRepository;
import dev.adrianaparaschivei.authservice.service.AuthenticationService;
import dev.adrianaparaschivei.authservice.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  @Override
  @Transactional
  public AuthenticationResponseDto register(RegisterRequestDto request) {
    log.info("Registering new user with email: {}", request.email());
    
    // Check if user already exists
    if (userRepository.existsByEmail(request.email())) {
      log.warn("Registration failed: Email already exists: {}", request.email());
      throw new dev.adrianaparaschivei.authservice.exception.DuplicateUserException("Email already registered");
    }
    
    if (userRepository.existsByUsername(request.username())) {
      log.warn("Registration failed: Username already exists: {}", request.username());
      throw new dev.adrianaparaschivei.authservice.exception.DuplicateUserException("Username already taken");
    }
    
    User user = User.builder()
            .username(request.username())
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))
            .role(Role.USER)
            .build();
    
    userRepository.save(user);
    log.info("User registered successfully: {}", user.getEmail());
    
    String jwtToken = jwtService.generateToken(user);
    
    return AuthenticationResponseDto.builder()
            .token(jwtToken)
            .build();
  }

  @Override
  public AuthenticationResponseDto login(LoginRequestDto request) {
    log.info("Attempting login for user: {}", request.email());
    
    authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
    );
    
    User user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new UserEmailNotFoundException("User not found with email: " + request.email()));
    
    log.info("User logged in successfully: {}", user.getEmail());
    
    String jwtToken = jwtService.generateToken(user);
    
    return AuthenticationResponseDto.builder()
            .token(jwtToken)
            .build();
  }
}
