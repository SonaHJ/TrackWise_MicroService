package com.sona.gateway.filters;

import com.sona.gateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);
    
    @Autowired
    private RouteValidator validator;

    @Autowired
    private JwtUtil jwtUtil;

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            logger.info("Processing request: {} {}", 
                exchange.getRequest().getMethod(), 
                exchange.getRequest().getPath());
                
            if (validator.isSecured.test(exchange.getRequest())) {
                logger.debug("Route requires authentication");
                
                // Check if header contains token
                if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                    logger.warn("Missing Authorization header");
                    return handleError(exchange, "Missing authorization header", HttpStatus.UNAUTHORIZED);
                }

                String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
                logger.debug("Authorization header found: {}", 
                    authHeader != null ? authHeader.substring(0, Math.min(20, authHeader.length())) + "..." : "null");
                    
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    logger.warn("Invalid Authorization header format");
                    return handleError(exchange, "Invalid authorization header format. Expected 'Bearer <token>'", HttpStatus.BAD_REQUEST);
                }

                String token = authHeader.substring(7);
                try {
                    logger.debug("Validating JWT token...");
                    jwtUtil.validateToken(token);
                    logger.debug("Token validation successful");
                    
                    // Just validate the token and forward the request as is
                    logger.debug("Token validation successful, forwarding request");
                    return chain.filter(exchange);
                        
                } catch (ExpiredJwtException ex) {
                    logger.warn("Expired JWT token: {}", ex.getMessage());
                    return handleError(exchange, "Token has expired", HttpStatus.UNAUTHORIZED);
                } catch (UnsupportedJwtException ex) {
                    logger.warn("Unsupported JWT token: {}", ex.getMessage());
                    return handleError(exchange, "Unsupported token", HttpStatus.BAD_REQUEST);
                } catch (MalformedJwtException ex) {
                    logger.warn("Malformed JWT token: {}", ex.getMessage());
                    return handleError(exchange, "Invalid token format", HttpStatus.BAD_REQUEST);
                } catch (SignatureException ex) {
                    logger.warn("Invalid JWT signature: {}", ex.getMessage());
                    return handleError(exchange, "Invalid token signature", HttpStatus.FORBIDDEN);
                } catch (IllegalArgumentException ex) {
                    logger.warn("JWT token is empty or null: {}", ex.getMessage());
                    return handleError(exchange, "Token is required", HttpStatus.BAD_REQUEST);
                } catch (Exception ex) {
                    logger.error("Unexpected error during token validation: {}", ex.getMessage(), ex);
                    return handleError(exchange, "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);
                }
            }
            return chain.filter(exchange);
        };
    }

    private Mono<Void> handleError(ServerWebExchange exchange, String error, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        // Create error response body
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", status.value());
        errorResponse.put("error", status.getReasonPhrase());
        errorResponse.put("message", error);
        errorResponse.put("path", exchange.getRequest().getPath().value());
        
        String responseBody = "{\"status\":" + status.value() + 
                            ",\"error\":\"" + status.getReasonPhrase() + 
                            "\",\"message\":\"" + error + 
                            "\",\"path\":\"" + exchange.getRequest().getPath().value() + "\"}";
        
        byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }

    public static class Config {
        // Configuration properties if needed
    }
}