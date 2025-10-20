package com.sona.gateway.filters;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * RequestFilter for handling any request-specific logic.
 * CORS is handled by CorsGlobalConfiguration.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1) // Make sure this runs after CORS filter
public class RequestFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        // Add any request processing logic here if needed
        return chain.filter(exchange);
    }
}
