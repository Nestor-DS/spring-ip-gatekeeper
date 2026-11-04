package com.ndsp.groogy.domain.port;

import com.ndsp.groogy.domain.model.AccessRequest;
import com.ndsp.groogy.domain.model.ConnectedClientInfo;
import com.ndsp.groogy.domain.model.IpAccessGrant;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de dominio para la administracion y control dinamico de IPs (Java 8).
 */
public interface IpManagementPort {

    boolean isIpBlocked(String clientIp);

    boolean isIpExplicitlyAllowed(String clientIp);

    void grantAccess(String clientIp, Long durationMinutes, String reason);

    void blockIp(String clientIp, String reason);

    void unblockIp(String clientIp);

    void removeGrant(String clientIp);

    List<IpAccessGrant> getAllGrants();

    AccessRequest submitAccessRequest(String clientIp, String requestedBy, String justification);

    List<AccessRequest> getAccessRequests();

    Optional<AccessRequest> findRequestById(String requestId);

    boolean canRequestAccess(String clientIp, long cooldownMinutes);

    long getCooldownRemainingSeconds(String clientIp, long cooldownMinutes);

    void recordClientActivity(String clientIp, String username, String path, boolean allowed);

    List<ConnectedClientInfo> getConnectedClients();
}
