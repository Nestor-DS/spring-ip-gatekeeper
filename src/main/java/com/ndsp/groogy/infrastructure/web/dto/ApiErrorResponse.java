package com.ndsp.groogy.infrastructure.web.dto;

import java.time.Instant;

/**
 * Estructura JSON estandarizada para todas las respuestas de error (400, 401, 403, 429, 500) en Java 8.
 */
public final class ApiErrorResponse {

    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final String clientIp;
    private final Instant timestamp;

    public ApiErrorResponse(int status, String error, String message, String path, String clientIp, Instant timestamp) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.clientIp = clientIp;
        this.timestamp = timestamp;
    }

    public static ApiErrorResponse of(int status, String error, String message, String path, String clientIp) {
        return new ApiErrorResponse(status, error, message, path, clientIp, Instant.now());
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public String getClientIp() {
        return clientIp;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
