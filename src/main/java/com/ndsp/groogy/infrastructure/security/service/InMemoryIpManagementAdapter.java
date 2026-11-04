package com.ndsp.groogy.infrastructure.security.service;

import com.ndsp.groogy.domain.model.AccessRequest;
import com.ndsp.groogy.domain.model.ConnectedClientInfo;
import com.ndsp.groogy.domain.model.IpAccessGrant;
import com.ndsp.groogy.domain.port.IpManagementPort;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador de infraestructura en memoria para la gestion dinamica de IPs, solicitudes de acceso y clientes conectados (Java 8).
 */
@Service
public class InMemoryIpManagementAdapter implements IpManagementPort {

    private final Map<String, IpAccessGrant> grantsByIp = new ConcurrentHashMap<String, IpAccessGrant>();
    private final Map<String, AccessRequest> accessRequests = new ConcurrentHashMap<String, AccessRequest>();
    private final Map<String, Instant> lastRequestTimeByIp = new ConcurrentHashMap<String, Instant>();
    private final Map<String, ConnectedClientInfo> connectedClients = new ConcurrentHashMap<String, ConnectedClientInfo>();

    @Override
    public boolean isIpBlocked(String clientIp) {
        if (clientIp == null) {
            return false;
        }
        IpAccessGrant grant = grantsByIp.get(clientIp.trim());
        if (grant == null) {
            return false;
        }
        if (grant.isBlocked()) {
            if (grant.isExpired()) {
                grantsByIp.remove(clientIp.trim());
                return false;
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean isIpExplicitlyAllowed(String clientIp) {
        if (clientIp == null) {
            return false;
        }
        IpAccessGrant grant = grantsByIp.get(clientIp.trim());
        if (grant == null || grant.isBlocked()) {
            return false;
        }
        if (grant.isExpired()) {
            grantsByIp.remove(clientIp.trim());
            return false;
        }
        return true;
    }

    @Override
    public void grantAccess(String clientIp, Long durationMinutes, String reason) {
        if (clientIp == null || clientIp.trim().isEmpty()) {
            return;
        }
        String ip = clientIp.trim();
        Instant expiresAt = (durationMinutes != null && durationMinutes > 0)
                ? Instant.now().plus(Duration.ofMinutes(durationMinutes))
                : null;

        grantsByIp.put(ip, new IpAccessGrant(ip, false, expiresAt, reason != null ? reason : "Autorizado por Admin"));
    }

    @Override
    public void blockIp(String clientIp, String reason) {
        if (clientIp == null || clientIp.trim().isEmpty()) {
            return;
        }
        String ip = clientIp.trim();
        grantsByIp.put(ip, new IpAccessGrant(ip, true, null, reason != null ? reason : "Bloqueado por Admin"));
    }

    @Override
    public void unblockIp(String clientIp) {
        if (clientIp != null) {
            grantsByIp.remove(clientIp.trim());
        }
    }

    @Override
    public void removeGrant(String clientIp) {
        if (clientIp != null) {
            grantsByIp.remove(clientIp.trim());
        }
    }

    @Override
    public List<IpAccessGrant> getAllGrants() {
        // Limpiar expirados
        List<String> expiredKeys = new ArrayList<String>();
        for (Map.Entry<String, IpAccessGrant> entry : grantsByIp.entrySet()) {
            if (entry.getValue().isExpired()) {
                expiredKeys.add(entry.getKey());
            }
        }
        for (String key : expiredKeys) {
            grantsByIp.remove(key);
        }
        return new ArrayList<IpAccessGrant>(grantsByIp.values());
    }

    @Override
    public AccessRequest submitAccessRequest(String clientIp, String requestedBy, String justification) {
        String ip = clientIp != null ? clientIp.trim() : "desconocida";
        String id = UUID.randomUUID().toString();
        AccessRequest request = new AccessRequest(id, ip, requestedBy, justification, Instant.now());
        accessRequests.put(id, request);
        lastRequestTimeByIp.put(ip, Instant.now());
        return request;
    }

    @Override
    public List<AccessRequest> getAccessRequests() {
        List<AccessRequest> list = new ArrayList<AccessRequest>(accessRequests.values());
        Collections.sort(list, new Comparator<AccessRequest>() {
            @Override
            public int compare(AccessRequest o1, AccessRequest o2) {
                return o2.getCreatedAt().compareTo(o1.getCreatedAt());
            }
        });
        return list;
    }

    @Override
    public Optional<AccessRequest> findRequestById(String requestId) {
        if (requestId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(accessRequests.get(requestId));
    }

    @Override
    public boolean canRequestAccess(String clientIp, long cooldownMinutes) {
        if (clientIp == null) {
            return true;
        }
        Instant lastTime = lastRequestTimeByIp.get(clientIp.trim());
        if (lastTime == null) {
            return true;
        }
        Duration elapsed = Duration.between(lastTime, Instant.now());
        return elapsed.toMinutes() >= cooldownMinutes;
    }

    @Override
    public long getCooldownRemainingSeconds(String clientIp, long cooldownMinutes) {
        if (clientIp == null) {
            return 0L;
        }
        Instant lastTime = lastRequestTimeByIp.get(clientIp.trim());
        if (lastTime == null) {
            return 0L;
        }
        Duration elapsed = Duration.between(lastTime, Instant.now());
        long remaining = (cooldownMinutes * 60) - elapsed.getSeconds();
        return Math.max(0L, remaining);
    }

    @Override
    public void recordClientActivity(String clientIp, String username, String path, boolean allowed) {
        if (clientIp == null || clientIp.trim().isEmpty()) {
            return;
        }
        String ip = clientIp.trim();
        connectedClients.put(ip, new ConnectedClientInfo(ip, username, path, Instant.now(), allowed));
    }

    @Override
    public List<ConnectedClientInfo> getConnectedClients() {
        List<ConnectedClientInfo> list = new ArrayList<ConnectedClientInfo>(connectedClients.values());
        Collections.sort(list, new Comparator<ConnectedClientInfo>() {
            @Override
            public int compare(ConnectedClientInfo o1, ConnectedClientInfo o2) {
                return o2.getLastSeen().compareTo(o1.getLastSeen());
            }
        });
        return list;
    }
}
