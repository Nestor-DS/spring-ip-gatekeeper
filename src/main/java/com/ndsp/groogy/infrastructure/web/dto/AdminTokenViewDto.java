package com.ndsp.groogy.infrastructure.web.dto;

import java.util.Set;

/**
 * DTO para representar un Token JWT activo visible desde el panel de administración (Java 8).
 * Contiene el token completo, prefijo recortado para la tabla, usuario, roles y timestamps en milisegundos y formato legible.
 */
public final class AdminTokenViewDto {

    private final String token;
    private final String preview;
    private final String username;
    private final Set<String> roles;
    private final long issuedAtEpochMs;
    private final long expiresAtEpochMs;
    private final String issuedAtFormatted;
    private final String expiresAtFormatted;

    public AdminTokenViewDto(
            String token,
            String preview,
            String username,
            Set<String> roles,
            long issuedAtEpochMs,
            long expiresAtEpochMs,
            String issuedAtFormatted,
            String expiresAtFormatted
    ) {
        this.token = token;
        this.preview = preview;
        this.username = username;
        this.roles = roles;
        this.issuedAtEpochMs = issuedAtEpochMs;
        this.expiresAtEpochMs = expiresAtEpochMs;
        this.issuedAtFormatted = issuedAtFormatted;
        this.expiresAtFormatted = expiresAtFormatted;
    }

    public String getToken() {
        return token;
    }

    public String getPreview() {
        return preview;
    }

    public String getUsername() {
        return username;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public long getIssuedAtEpochMs() {
        return issuedAtEpochMs;
    }

    public long getExpiresAtEpochMs() {
        return expiresAtEpochMs;
    }

    public String getIssuedAtFormatted() {
        return issuedAtFormatted;
    }

    public String getExpiresAtFormatted() {
        return expiresAtFormatted;
    }
}
