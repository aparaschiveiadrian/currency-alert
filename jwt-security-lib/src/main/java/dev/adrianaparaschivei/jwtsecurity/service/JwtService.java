package dev.adrianaparaschivei.jwtsecurity.service;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;

/**
 * Service interface for JWT operations.
 * Provides methods for token generation, validation, and claim extraction.
 */
public interface JwtService {
    
    /**
     * Extracts the email/username from the JWT token
     *
     * @param token the JWT token
     * @return the email/username (subject) from the token
     */
    String extractUsername(String token);
    
    /**
     * Extracts a specific claim from the JWT token
     *
     * @param token the JWT token
     * @param claim the name of the claim to extract
     * @return the claim value as String, or null if not found
     */
    String extractClaim(String token, String claim);
    
    /**
     * Generates a JWT token for the given user
     *
     * @param userDetails the user details
     * @return the generated JWT token
     */
    String generateToken(UserDetails userDetails);
    
    /**
     * Generates a JWT token with extra claims
     *
     * @param extraClaims additional claims to include in the token
     * @param userDetails the user details
     * @return the generated JWT token
     */
    String generateToken(Map<String, Object> extraClaims, UserDetails userDetails);
    
    /**
     * Validates if the token is valid for the given user
     *
     * @param token the JWT token
     * @param userDetails the user details to validate against
     * @return true if token is valid, false otherwise
     */
    boolean isTokenValid(String token, UserDetails userDetails);
    
    /**
     * Checks if the token is expired
     *
     * @param token the JWT token
     * @return true if token is expired, false otherwise
     */
    boolean isTokenExpired(String token);
}

