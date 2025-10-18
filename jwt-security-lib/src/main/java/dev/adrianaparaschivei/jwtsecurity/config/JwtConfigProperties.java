package dev.adrianaparaschivei.jwtsecurity.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT configuration properties.
 * Can be configured via application.yml with prefix "jwt"
 */
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfigProperties {
    private String secretKey;
    private long expirationTime;
    private long refreshExpirationTime;
}

