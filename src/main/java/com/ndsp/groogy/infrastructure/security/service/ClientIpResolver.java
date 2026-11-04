package com.ndsp.groogy.infrastructure.security.service;

import com.ndsp.groogy.infrastructure.config.IpWhitelistProperties;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * Componente utilitario con responsabilidad unica (SRP): resolver la IP del cliente
 * considerando cabeceras de proxy o simulacion cuando 'trust-forwarded-header' esta activo (Java 8).
 */
@Component
public class ClientIpResolver {

    private static final String X_FORWARDED_FOR_HEADER = "X-Forwarded-For";

    private final IpWhitelistProperties properties;

    public ClientIpResolver(IpWhitelistProperties properties) {
        this.properties = properties;
    }

    public String resolve(HttpServletRequest request) {
        if (properties.isTrustForwardedHeader()) {
            String forwardedFor = request.getHeader(X_FORWARDED_FOR_HEADER);
            if (forwardedFor != null && !forwardedFor.trim().isEmpty()) {
                return forwardedFor.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }
}
