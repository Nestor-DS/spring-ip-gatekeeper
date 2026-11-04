package com.ndsp.groogy.application.usecase;

import com.ndsp.groogy.domain.model.AccessRequest;
import com.ndsp.groogy.domain.model.ConnectedClientInfo;
import com.ndsp.groogy.domain.model.IpAccessGrant;
import com.ndsp.groogy.domain.port.IpManagementPort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Caso de uso para la administracion de IPs: bloqueo, desbloqueo, autorizaciones temporales o permanentes y atencion de solicitudes (Java 8).
 */
@Service
public class AdminIpManagementUseCase {

    private final IpManagementPort ipManagement;

    public AdminIpManagementUseCase(IpManagementPort ipManagement) {
        this.ipManagement = ipManagement;
    }

    public void grantAccess(String ip, Long durationMinutes, String reason) {
        ipManagement.grantAccess(ip, durationMinutes, reason);
    }

    public void blockIp(String ip, String reason) {
        ipManagement.blockIp(ip, reason);
    }

    public void unblockIp(String ip) {
        ipManagement.unblockIp(ip);
    }

    public void removeGrant(String ip) {
        ipManagement.removeGrant(ip);
    }

    public void approveRequest(String requestId, Long durationMinutes) {
        AccessRequest request = ipManagement.findRequestById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + requestId));

        request.setStatus(AccessRequest.Status.APPROVED);
        request.setAccessDurationMinutes(durationMinutes);
        ipManagement.grantAccess(request.getIpAddress(), durationMinutes, "Aprobado por Admin: " + request.getJustification());
    }

    public void rejectRequest(String requestId, boolean blockIp) {
        AccessRequest request = ipManagement.findRequestById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + requestId));

        request.setStatus(AccessRequest.Status.REJECTED);
        if (blockIp) {
            ipManagement.blockIp(request.getIpAddress(), "Rechazado y bloqueado por Admin");
        }
    }

    public List<AccessRequest> listRequests() {
        return ipManagement.getAccessRequests();
    }

    public List<IpAccessGrant> listGrants() {
        return ipManagement.getAllGrants();
    }

    public List<ConnectedClientInfo> listConnectedClients() {
        return ipManagement.getConnectedClients();
    }
}
