package com.ndsp.groogy.domain.model;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Value Object inmutable que representa un token JWT emitido junto con sus metadatos (Java 8).
 */
public final class AuthToken {

    private final String token;
    private final String subject;
    private final Set<String> roles;
    private final Instant issuedAt;
    private final Instant expiresAt;

    public AuthToken(String token, String subject, Set<String> roles, Instant issuedAt, Instant expiresAt) {
        this.token = token;
        this.subject = subject;
        this.roles = roles != null ? Collections.unmodifiableSet(new HashSet<String>(roles)) : Collections.<String>emptySet();
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
    }

    public String getSubject() {
        return subject;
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
