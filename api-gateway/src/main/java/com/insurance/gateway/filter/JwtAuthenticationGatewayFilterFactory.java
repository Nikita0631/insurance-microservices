package com.insurance.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Global-ish gateway filter that validates the JWT on every route it is
 * applied to (see application.yml). The gateway itself does not carry
 * business/role logic - it only rejects missing/invalid/expired tokens
 * early, before the request reaches a downstream service. Fine-grained
 * RBAC (CUSTOMER/AGENT/ADMIN) is still enforced inside each microservice.
 */
@Component
public class JwtAuthenticationGatewayFilterFactory
        extends AbstractGatewayFilterFactory<JwtAuthenticationGatewayFilterFactory.Config> {

    private final JwtUtil jwtUtil;

    private static final List<String> OPEN_PATHS = List.of(
            "/api/auth/register",
            "/api/auth/login"
    );

    public JwtAuthenticationGatewayFilterFactory(JwtUtil jwtUtil) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getURI().getPath();

            if (OPEN_PATHS.stream().anyMatch(path::startsWith)) {
                return chain.filter(exchange);
            }

            ServerHttpRequest request = exchange.getRequest();
            String header = request.getHeaders().getFirst("Authorization");

            if (header == null || !header.startsWith("Bearer ") || !jwtUtil.isTokenValid(header.substring(7))) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            return chain.filter(exchange);
        };
    }

    public static class Config {
        // no per-route configuration needed for this simple example
    }
}
