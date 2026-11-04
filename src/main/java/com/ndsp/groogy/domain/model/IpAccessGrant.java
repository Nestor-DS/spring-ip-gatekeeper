package com.ndsp.groogy.domain.model;

import java.time.Instant;

/**
 * Entidad de dominio que representa una autorizacion o bloqueo dinamico de IP (Java 8).
 */
public final class IpAccessGrant {

    private final String ipAddress;
    private boolean blocked;
    private Instant expiresAt; // null = permanente
    private final Instant grantedAt;
    private String reason;

    public IpAccessGrant(String ipAddress, boolean blocked, Instant expiresAt, String reason) {
        this.ipAddress = ipAddress;
        this.blocked = blocked;
        this.expiresAt = expiresAt;
        this.grantedAt = Instant.now();
        this.reason = reason;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getGrantedAt() {
        return grantedAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    public boolean isPermanent() {
        return expiresAt == null;
    }
}
