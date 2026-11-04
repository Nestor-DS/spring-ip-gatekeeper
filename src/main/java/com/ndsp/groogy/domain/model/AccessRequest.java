package com.ndsp.groogy.domain.model;

import java.time.Instant;

/**
 * Entidad de dominio que representa una solicitud de acceso enviada por una IP no reconocida (Java 8).
 */
public final class AccessRequest {

    public enum Status {
        PENDING, APPROVED, REJECTED
    }

    private final String id;
    private final String ipAddress;
    private final String requestedBy;
    private final String justification;
    private final Instant createdAt;
    private Status status;
    private Long accessDurationMinutes; // null = permanente

    public AccessRequest(String id, String ipAddress, String requestedBy, String justification, Instant createdAt) {
        this.id = id;
        this.ipAddress = ipAddress;
        this.requestedBy = requestedBy;
        this.justification = justification;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.status = Status.PENDING;
    }

    public String getId() {
        return id;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public String getJustification() {
        return justification;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Long getAccessDurationMinutes() {
        return accessDurationMinutes;
    }

    public void setAccessDurationMinutes(Long accessDurationMinutes) {
        this.accessDurationMinutes = accessDurationMinutes;
    }
}
