package com.klu.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    private final SecretKey key;

    public JwtGatewayFilter(
            @Value("${jwt.secret}") String secret) {

        this.key = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path = exchange.getRequest()
                .getURI()
                .getPath();

        HttpMethod method = exchange.getRequest()
                .getMethod();

        // Public endpoints
        if (path.equals("/auth/login") ||
                path.equals("/auth/register")) {

            return chain.filter(exchange);
        }

        // Get JWT from Authorization header
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            return unauthorized(
                    exchange,
                    "Missing Bearer token"
            );
        }

        String token = authHeader.substring(7);

        try {

            // Validate JWT
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String username = claims.getSubject();

            if (username == null ||
                    username.isBlank()) {

                return unauthorized(
                        exchange,
                        "Invalid JWT subject"
                );
            }

            String role = claims.get(
                    "role",
                    String.class
            );

            if (role == null ||
                    role.isBlank()) {

                return unauthorized(
                        exchange,
                        "Role missing in JWT"
                );
            }

            // PUT is ADMIN only
            if (method == HttpMethod.PUT) {

                if (!role.equals("ADMIN")) {

                    return forbidden(
                            exchange,
                            "Admin role required"
                    );
                }
            }

            // DELETE /orders/{id}
            // USER and ADMIN are both allowed.
            // Order Service will check ownership.
            if (method == HttpMethod.DELETE &&
                    path.startsWith("/orders/")) {

                // USER and ADMIN allowed
            }

            // Add authenticated user information
            ServerWebExchange modifiedExchange =
                    exchange.mutate()
                            .request(request ->
                                    request.headers(headers -> {

                                        headers.set(
                                                "X-Authenticated-User",
                                                username
                                        );

                                        headers.set(
                                                "X-Authenticated-Role",
                                                role
                                        );
                                    })
                            )
                            .build();

            return chain.filter(modifiedExchange);

        } catch (Exception e) {

            return unauthorized(
                    exchange,
                    "Invalid or expired JWT"
            );
        }
    }

    private Mono<Void> unauthorized(
            ServerWebExchange exchange,
            String message) {

        exchange.getResponse()
                .setStatusCode(
                        HttpStatus.UNAUTHORIZED
                );

        byte[] bytes = message.getBytes(
                StandardCharsets.UTF_8
        );

        return exchange.getResponse().writeWith(
                Mono.just(
                        exchange.getResponse()
                                .bufferFactory()
                                .wrap(bytes)
                )
        );
    }

    private Mono<Void> forbidden(
            ServerWebExchange exchange,
            String message) {

        exchange.getResponse()
                .setStatusCode(
                        HttpStatus.FORBIDDEN
                );

        byte[] bytes = message.getBytes(
                StandardCharsets.UTF_8
        );

        return exchange.getResponse().writeWith(
                Mono.just(
                        exchange.getResponse()
                                .bufferFactory()
                                .wrap(bytes)
                )
        );
    }

    @Override
    public int getOrder() {
        return -100;
    }
}