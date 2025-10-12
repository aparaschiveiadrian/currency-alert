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
    
    /**
     * Secret key for JWT signing (should be at least 256 bits for HS256)
     */
    private String secretKey;
    
    /**
     * JWT expiration time in milliseconds (default: 24 hours)
     */
    private long expirationTime = 86400000L; // 24 hours
    
    /**
     * JWT refresh token expiration time in milliseconds (default: 7 days)
     */
    private long refreshExpirationTime = 604800000L; // 7 days
}

