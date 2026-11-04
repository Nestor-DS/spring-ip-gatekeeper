package com.ndsp.groogy.domain.model;

import java.time.Instant;

/**
 * Registro de una IP conectada/activa en el sistema con su ultimo acceso y token asociado (Java 8).
 */
public final class ConnectedClientInfo {

    private final String ipAddress;
    private final String username;
    private final String lastPath;
    private final Instant lastSeen;
    private final boolean allowed;

    public ConnectedClientInfo(String ipAddress, String username, String lastPath, Instant lastSeen, boolean allowed) {
        this.ipAddress = ipAddress;
        this.username = username != null ? username : "Anónimo";
        this.lastPath = lastPath;
        this.lastSeen = lastSeen != null ? lastSeen : Instant.now();
        this.allowed = allowed;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getUsername() {
        return username;
    }

    public String getLastPath() {
        return lastPath;
    }

    public Instant getLastSeen() {
        return lastSeen;
    }

    public boolean isAllowed() {
        return allowed;
    }
}
