package com.ndsp.groogy.application.usecase;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Caso de uso de negocio para consultar datos protegidos (requiere IP en whitelist, JWT valido y Rate Limit disponible).
 */
@Service
public class GetProtectedDataUseCase {

    public Map<String, Object> execute(String username, String clientIp) {
        Map<String, Object> response = new LinkedHashMap<String, Object>();
        response.put("message", "Acceso concedido al recurso protegido.");
        response.put("authenticatedUser", username);
        response.put("clientIp", clientIp);
        response.put("timestamp", Instant.now().toString());
        response.put("items", Arrays.asList(
                createServiceItem(101, "Core Banking API", "ONLINE"),
                createServiceItem(102, "Fraud Detection Engine", "ACTIVE"),
                createServiceItem(103, "Audit Trail Service", "SYNCED")
        ));
        return response;
    }

    private Map<String, Object> createServiceItem(int id, String service, String status) {
        Map<String, Object> item = new LinkedHashMap<String, Object>();
        item.put("id", id);
        item.put("service", service);
        item.put("status", status);
        return item;
    }
}
