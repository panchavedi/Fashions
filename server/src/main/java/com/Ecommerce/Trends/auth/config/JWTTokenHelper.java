package com.Ecommerce.Trends.auth.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Utility component for generating, parsing, and validating JWT tokens.
 * Handles all token-related operations for the authentication flow.
 */
@Component
public class JWTTokenHelper {

    @Value("${jwt.auth.app}")
    private String appName;

    @Value("${jwt.auth.secret_key}")
    private String secretKey;

    @Value("${jwt.auth.expires_in}")
    private int expiresIn;

    /**
     * Creates a new JWT token for the given user identity.
     */
    public String generateToken(String userIdentity) {
        return Jwts.builder()
                .issuer(appName)
                .subject(userIdentity)
                .issuedAt(new Date())
                .expiration(computeExpirationDate())
                .signWith(resolveSigningKey())
                .compact();
    }

    /**
     * Extracts the Bearer token from the HTTP request Authorization header.
     */
    public String getToken(HttpServletRequest request) {
        String authorizationValue = extractAuthorizationHeader(request);

        if (authorizationValue != null && authorizationValue.startsWith("Bearer ")) {
            return authorizationValue.substring(7);
        }
        return authorizationValue;
    }

    /**
     * Validates the token against the provided user details.
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String extractedUser = getUserNameFromToken(token);
        boolean isUserValid = extractedUser != null && extractedUser.equals(userDetails.getUsername());
        boolean isNotExpired = !hasTokenExpired(token);
        return isUserValid && isNotExpired;
    }

    /**
     * Retrieves the username (subject) embedded in the given token.
     */
    public String getUserNameFromToken(String token) {
        String subject;
        try {
            final Claims claims = extractAllClaims(token);
            subject = claims.getSubject();
        } catch (Exception ex) {
            subject = null;
        }
        return subject;
    }

    // --- Private helper methods ---

    private Key resolveSigningKey() {
        byte[] decodedKeyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(decodedKeyBytes);
    }

    private Date computeExpirationDate() {
        long currentTimeMillis = System.currentTimeMillis();
        return new Date(currentTimeMillis + expiresIn * 1000L);
    }

    private boolean hasTokenExpired(String token) {
        Date expirationDate = fetchExpirationDate(token);
        return expirationDate.before(new Date());
    }

    private Date fetchExpirationDate(String token) {
        Date expirationDate;
        try {
            final Claims claims = extractAllClaims(token);
            expirationDate = claims.getExpiration();
        } catch (Exception ex) {
            expirationDate = null;
        }
        return expirationDate;
    }

    private String extractAuthorizationHeader(HttpServletRequest request) {
        return request.getHeader("Authorization");
    }

    private Claims extractAllClaims(String token) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .setSigningKey(resolveSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception ex) {
            claims = null;
        }
        return claims;
    }
}
