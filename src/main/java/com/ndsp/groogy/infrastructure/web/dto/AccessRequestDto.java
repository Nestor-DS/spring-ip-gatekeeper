package com.ndsp.groogy.infrastructure.web.dto;

import javax.validation.constraints.NotBlank;

/**
 * DTO para la solicitud de acceso enviada por un usuario cuya IP no esta reconocida (Java 8).
 */
public class AccessRequestDto {

    private String clientIp;

    @NotBlank(message = "El nombre o correo del solicitante es requerido")
    private String requestedBy;

    @NotBlank(message = "Debes indicar una justificación para solicitar acceso")
    private String justification;

    public AccessRequestDto() {
    }

    public AccessRequestDto(String clientIp, String requestedBy, String justification) {
        this.clientIp = clientIp;
        this.requestedBy = requestedBy;
        this.justification = justification;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }
}
