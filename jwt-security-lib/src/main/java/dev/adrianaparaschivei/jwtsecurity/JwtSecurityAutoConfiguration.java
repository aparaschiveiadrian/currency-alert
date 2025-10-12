package dev.adrianaparaschivei.jwtsecurity;

import dev.adrianaparaschivei.jwtsecurity.config.JwtConfigProperties;
import dev.adrianaparaschivei.jwtsecurity.filter.JwtAuthenticationFilter;
import dev.adrianaparaschivei.jwtsecurity.service.JwtService;
import dev.adrianaparaschivei.jwtsecurity.service.impl.JwtServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * Auto-configuration for JWT Security Library.
 * Automatically configures JWT beans when this library is on the classpath.
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(JwtConfigProperties.class)
public class JwtSecurityAutoConfiguration {

    public JwtSecurityAutoConfiguration() {
        log.info("JWT Security Library auto-configuration initialized");
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtService jwtService(JwtConfigProperties jwtConfigProperties) {
        log.info("Creating JwtService bean");
        return new JwtServiceImpl(jwtConfigProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(
            JwtService jwtService,
            UserDetailsService userDetailsService
    ) {
        log.info("Creating JwtAuthenticationFilter bean");
        return new JwtAuthenticationFilter(jwtService, userDetailsService);
    }
}

