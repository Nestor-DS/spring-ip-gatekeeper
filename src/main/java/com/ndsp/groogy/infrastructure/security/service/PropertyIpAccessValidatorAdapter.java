package com.ndsp.groogy.infrastructure.security.service;

import com.ndsp.groogy.domain.port.IpAccessValidatorPort;
import com.ndsp.groogy.domain.port.IpManagementPort;
import com.ndsp.groogy.infrastructure.config.AdminSecurityProperties;
import com.ndsp.groogy.infrastructure.config.IpWhitelistProperties;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador de infraestructura que valida si un path requiere IP y valida contra properties y permisos dinamicos (Java 8).
 */
@Component
public class PropertyIpAccessValidatorAdapter implements IpAccessValidatorPort {

    private final IpWhitelistProperties properties;
    private final AdminSecurityProperties adminProperties;
    private final IpManagementPort ipManagement;
    private final List<IpAddressMatcher> ipMatchers;
    private final List<IpAddressMatcher> adminIpMatchers;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public PropertyIpAccessValidatorAdapter(
            IpWhitelistProperties properties,
            AdminSecurityProperties adminProperties,
            IpManagementPort ipManagement
    ) {
        this.properties = properties;
        this.adminProperties = adminProperties;
        this.ipManagement = ipManagement;

        this.ipMatchers = new ArrayList<IpAddressMatcher>();
        if (properties.getAllowedIps() != null) {
            for (String ip : properties.getAllowedIps()) {
                if (ip != null && !ip.trim().isEmpty()) {
                    this.ipMatchers.add(new IpAddressMatcher(ip.trim()));
                }
            }
        }

        this.adminIpMatchers = new ArrayList<IpAddressMatcher>();
        if (adminProperties.getAllowedIps() != null) {
            for (String ip : adminProperties.getAllowedIps()) {
                if (ip != null && !ip.trim().isEmpty()) {
                    this.adminIpMatchers.add(new IpAddressMatcher(ip.trim()));
                }
            }
        }
    }

    @Override
    public boolean isPathProtected(String requestPath) {
        if (!properties.isEnabled() || requestPath == null) {
            return false;
        }
        for (String pattern : properties.getProtectedPaths()) {
            if (pathMatcher.match(pattern.trim(), requestPath)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isAdminPath(String requestPath) {
        if (requestPath == null || adminProperties.getPathPattern() == null) {
            return false;
        }
        for (String pattern : adminProperties.getPathPattern()) {
            if (pathMatcher.match(pattern.trim(), requestPath)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isIpAllowedForProtectedPaths(String clientIp) {
        if (!properties.isEnabled()) {
            return true;
        }
        if (clientIp == null || clientIp.trim().isEmpty()) {
            return false;
        }
        String normalizedIp = clientIp.trim();

        // 1. Si esta bloqueada explicitamente por el admin -> denegar de inmediato
        if (ipManagement.isIpBlocked(normalizedIp)) {
            return false;
        }

        // 2. Si el admin le otorgo permiso dinamico temporal o permanente -> permitir
        if (ipManagement.isIpExplicitlyAllowed(normalizedIp)) {
            return true;
        }

        // 3. Validar contra la lista estatica de application.properties
        for (IpAddressMatcher matcher : ipMatchers) {
            if (matchesSafely(matcher, normalizedIp)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isIpAllowedForAdmin(String clientIp) {
        if (clientIp == null || clientIp.trim().isEmpty()) {
            return false;
        }
        String normalizedIp = clientIp.trim();
        for (IpAddressMatcher matcher : adminIpMatchers) {
            if (matchesSafely(matcher, normalizedIp)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<String> getAllowedIps() {
        return properties.getAllowedIps();
    }

    @Override
    public List<String> getAdminAllowedIps() {
        return adminProperties.getAllowedIps();
    }

    @Override
    public List<String> getProtectedPaths() {
        return properties.getProtectedPaths();
    }

    private boolean matchesSafely(IpAddressMatcher matcher, String ip) {
        try {
            return matcher.matches(ip);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
