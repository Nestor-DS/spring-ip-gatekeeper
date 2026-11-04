package com.ndsp.groogy.infrastructure.web.dto;

import java.time.Instant;
import java.util.Set;

/**
 * DTO de salida al autenticar exitosamente con JWT (Java 8).
 */
public final class LoginResponse {

    private final String token;
    private final String tokenType;
    private final String username;
    private final Set<String> roles;
    private final Instant issuedAt;
    private final Instant expiresAt;

    public LoginResponse(String token, String tokenType, String username, Set<String> roles, Instant issuedAt, Instant expiresAt) {
        this.token = token;
        this.tokenType = tokenType;
        this.username = username;
        this.roles = roles;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getUsername() {
        return username;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
