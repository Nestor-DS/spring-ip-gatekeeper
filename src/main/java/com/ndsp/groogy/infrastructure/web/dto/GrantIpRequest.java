package com.ndsp.groogy.infrastructure.web.dto;

/**
 * DTO para otorgar o cambiar estado de IP desde la consola de admin (Java 8).
 */
public class GrantIpRequest {

    private String ipAddress;
    private Long durationMinutes; // null = permanente
    private String reason;

    public GrantIpRequest() {
    }

    public GrantIpRequest(String ipAddress, Long durationMinutes, String reason) {
        this.ipAddress = ipAddress;
        this.durationMinutes = durationMinutes;
        this.reason = reason;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Long getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Long durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
