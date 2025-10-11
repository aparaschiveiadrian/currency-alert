package dev.adrianaparaschivei.authservice.config;

import dev.adrianaparaschivei.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import dev.adrianaparaschivei.authservice.exception.UserEmailNotFoundException;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {

  private final UserRepository userRepository;

  @Bean
  public UserDetailsService userDetailsService(){
    return username -> userRepository.findByEmail(username)
            .orElseThrow(() -> new UserEmailNotFoundException("User not found"));
  }
}
