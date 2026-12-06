package com.eshoppingzone.gateway.security;

import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Validates the bearer token once at the edge and forwards the caller identity to the services as
 * X-User-Id / X-User-Role / X-User-Email. Identity headers sent by the client are always stripped first.
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        ServerHttpRequest sanitized = request.mutate().headers(h -> {
            h.remove("X-User-Id");
            h.remove("X-User-Role");
            h.remove("X-User-Email");
        }).build();

        if (HttpMethod.OPTIONS.equals(method) || RoutePolicy.isPublic(method, path)) {
            return chain.filter(exchange.mutate().request(sanitized).build());
        }

        String auth = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
        }
        Optional<Claims> claims = jwtUtil.parse(auth.substring(7));
        if (claims.isEmpty()) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }

        String role = String.valueOf(claims.get().get("role"));
        Object profileId = claims.get().get("profileId");
        String userId = profileId == null ? "" : profileId.toString();
        if (!RoutePolicy.isAllowed(role, userId, method, path)) {
            log.warn("User {} with role {} denied on {} {}", userId, role, method, path);
            return reject(exchange, HttpStatus.FORBIDDEN, "You are not allowed to perform this action");
        }

        ServerHttpRequest forwarded = sanitized.mutate()
                .header("X-User-Id", profileId == null ? "" : profileId.toString())
                .header("X-User-Role", role)
                .header("X-User-Email", claims.get().getSubject() == null ? "" : claims.get().getSubject())
                .build();
        return chain.filter(exchange.mutate().request(forwarded).build());
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"success\":false,\"message\":\"" + message + "\",\"data\":null}";
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
