package com.ndsp.groogy.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Propiedades exclusivas para la seccion de administracion y su whitelist de IP (Java 8).
 */
@ConfigurationProperties(prefix = "security.admin")
public class AdminSecurityProperties {

    private List<String> allowedIps = Arrays.asList("127.0.0.1", "0:0:0:0:0:0:0:1", "::1");
    private List<String> pathPattern = Arrays.asList("/admin/**", "/api/admin/**");
    private long accessRequestCooldownMinutes = 5;

    public List<String> getAllowedIps() {
        return allowedIps;
    }

    public void setAllowedIps(List<String> allowedIps) {
        this.allowedIps = allowedIps;
    }

    public List<String> getPathPattern() {
        return pathPattern;
    }

    public void setPathPattern(List<String> pathPattern) {
        this.pathPattern = pathPattern;
    }

    public long getAccessRequestCooldownMinutes() {
        return accessRequestCooldownMinutes;
    }

    public void setAccessRequestCooldownMinutes(long accessRequestCooldownMinutes) {
        this.accessRequestCooldownMinutes = accessRequestCooldownMinutes > 0 ? accessRequestCooldownMinutes : 5;
    }
}
