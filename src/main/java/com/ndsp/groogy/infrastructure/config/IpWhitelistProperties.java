package com.ndsp.groogy.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Propiedades tipadas desde application.properties bajo el prefijo 'security.ip-whitelist' (Java 8).
 */
@ConfigurationProperties(prefix = "security.ip-whitelist")
public class IpWhitelistProperties {

    private boolean enabled = true;
    private List<String> allowedIps = Arrays.asList("127.0.0.1", "0:0:0:0:0:0:0:1", "::1");
    private List<String> protectedPaths = Collections.singletonList("/api/protected/**");
    private boolean trustForwardedHeader = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getAllowedIps() {
        return allowedIps;
    }

    public void setAllowedIps(List<String> allowedIps) {
        this.allowedIps = allowedIps;
    }

    public List<String> getProtectedPaths() {
        return protectedPaths;
    }

    public void setProtectedPaths(List<String> protectedPaths) {
        this.protectedPaths = protectedPaths;
    }

    public boolean isTrustForwardedHeader() {
        return trustForwardedHeader;
    }

    public void setTrustForwardedHeader(boolean trustForwardedHeader) {
        this.trustForwardedHeader = trustForwardedHeader;
    }
}
