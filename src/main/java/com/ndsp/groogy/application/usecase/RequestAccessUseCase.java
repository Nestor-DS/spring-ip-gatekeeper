package com.ndsp.groogy.application.usecase;

import com.ndsp.groogy.domain.model.AccessRequest;
import com.ndsp.groogy.domain.port.IpManagementPort;
import com.ndsp.groogy.infrastructure.config.AdminSecurityProperties;
import org.springframework.stereotype.Service;

/**
 * Caso de uso para que una IP no reconocida solicite autorizacion al administrador respetando el cooldown de 5 minutos (Java 8).
 */
@Service
public class RequestAccessUseCase {

    private final IpManagementPort ipManagement;
    private final AdminSecurityProperties adminSecurityProperties;

    public RequestAccessUseCase(
            IpManagementPort ipManagement,
            AdminSecurityProperties adminSecurityProperties
    ) {
        this.ipManagement = ipManagement;
        this.adminSecurityProperties = adminSecurityProperties;
    }

    public AccessRequest execute(String clientIp, String requestedBy, String justification) {
        long cooldownMinutes = adminSecurityProperties.getAccessRequestCooldownMinutes();
        if (!ipManagement.canRequestAccess(clientIp, cooldownMinutes)) {
            long remainingSeconds = ipManagement.getCooldownRemainingSeconds(clientIp, cooldownMinutes);
            long minutes = remainingSeconds / 60;
            long seconds = remainingSeconds % 60;
            throw new IllegalStateException(
                    "Ya has enviado una solicitud recientemente. Por favor espera " +
                            (minutes > 0 ? minutes + "m " : "") + seconds + "s antes de enviar otra solicitud."
            );
        }

        return ipManagement.submitAccessRequest(clientIp, requestedBy, justification);
    }
}
