package com.ndsp.groogy.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades tipadas desde application.properties bajo el prefijo 'security.jwt' (Java 8).
 */
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {

    private String secret;
    private long expirationMs = 3_600_000L;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("La propiedad 'security.jwt.secret' debe tener al menos 32 caracteres.");
        }
        this.secret = secret;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public void setExpirationMs(long expirationMs) {
        this.expirationMs = expirationMs > 0 ? expirationMs : 3_600_000L;
    }
}
