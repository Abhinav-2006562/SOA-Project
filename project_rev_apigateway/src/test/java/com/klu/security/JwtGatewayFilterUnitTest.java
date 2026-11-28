package com.klu.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import com.klu.security.JwtGatewayFilter;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

class JwtGatewayFilterUnitTest {
    private static final String SECRET = "01234567890123456789012345678901";
    private JwtGatewayFilter filter;
    private GatewayFilterChain chain;

    @BeforeEach
    void setUp() {
        filter = new JwtGatewayFilter(SECRET);
        chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());
    }

    private String token(String username, String role) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder().subject(username).claim("role", role)
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(key).compact();
    }

    @Test
    void publicRegisterEndpointPassesWithoutToken() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/auth/register").build());
        filter.filter(exchange, chain).block();
        verify(chain).filter(exchange);
    }

    @Test
    void protectedEndpointWithoutTokenReturnsUnauthorized() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/products").build());
        filter.filter(exchange, chain).block();
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verifyNoInteractions(chain);
    }

    @Test
    void userCannotUsePutEndpoint() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.put("/products/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("harika", "USER"))
                        .build());
        filter.filter(exchange, chain).block();
        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
        verifyNoInteractions(chain);
    }

    @Test
    void adminCanUsePutEndpointAndAuthenticatedHeadersAreAdded() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.put("/products/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("admin", "ADMIN"))
                        .build());
        filter.filter(exchange, chain).block();
        verify(chain).filter(argThat(updated ->
                "admin".equals(updated.getRequest().getHeaders().getFirst("X-Authenticated-User"))
                && "ADMIN".equals(updated.getRequest().getHeaders().getFirst("X-Authenticated-Role"))));
    }
}
