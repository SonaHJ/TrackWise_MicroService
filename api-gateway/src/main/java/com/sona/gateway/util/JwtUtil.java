package com.sona.gateway.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);
    
    public static final String SECRET = "357638792F423F4428472B4B6250655368566D597133743677397A2443264629";

    /**
     * Extracts all claims from the token
     * @param token JWT token
     * @return Claims object containing all claims
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSignKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    /**
     * Validates the JWT token including its expiration
     *
     * @param token JWT token to validate
     * @throws ExpiredJwtException if the token is expired
     * @throws UnsupportedJwtException if the token is not supported
     * @throws MalformedJwtException if the token is malformed
     * @throws SignatureException if the token signature is invalid
     * @throws IllegalArgumentException if the token is empty or null
     */
    public void validateToken(String token) {
        logger.debug("Starting token validation");
        
        if (token == null || token.trim().isEmpty()) {
            String error = "Token is null or empty";
            logger.error(error);
            throw new IllegalArgumentException(error);
        }

        try {
            logger.debug("Parsing token...");
            Claims claims = extractAllClaims(token);
            logger.debug("Token parsed successfully. Claims: {}", claims);

            // Check expiration
            if (claims.getExpiration() == null) {
                String error = "Token has no expiration date";
                logger.error(error);
                throw new MalformedJwtException(error);
            }

            Date now = new Date();
            if (claims.getExpiration().before(now)) {
                String error = String.format("Token expired at: %s (Current time: %s)", 
                    claims.getExpiration(), now);
                logger.warn(error);
                throw new ExpiredJwtException(null, claims, error);
            }
            
            // Log token details
            logger.info("Token validated successfully for subject: {}", claims.getSubject());
            logger.debug("Token issued at: {}", claims.getIssuedAt());
            logger.debug("Token expires at: {}", claims.getExpiration());
            logger.debug("Token issuer: {}", claims.getIssuer());
            
        } catch (ExpiredJwtException ex) {
            logger.error("JWT token expired: {}", ex.getMessage());
            throw ex;
        } catch (UnsupportedJwtException ex) {
            logger.error("Unsupported JWT token: {}", ex.getMessage());
            throw ex;
        } catch (MalformedJwtException ex) {
            logger.error("Invalid JWT token: {}", ex.getMessage());
            throw ex;
        } catch (SignatureException ex) {
            logger.error("Invalid JWT signature. Expected key: {}", SECRET);
            throw new SignatureException("Invalid token signature");
        } catch (IllegalArgumentException ex) {
            logger.error("JWT claims string is empty: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error("Unexpected error validating token: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to validate token", ex);
        }
    }
    /**
     * Generates the signing key from the secret
     * @return Key object for JWT signing
     */
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}