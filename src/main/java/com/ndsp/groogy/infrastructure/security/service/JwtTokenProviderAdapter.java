package com.ndsp.groogy.infrastructure.security.service;

import com.ndsp.groogy.domain.model.AuthToken;
import com.ndsp.groogy.domain.model.UserAccount;
import com.ndsp.groogy.domain.port.TokenProviderPort;
import com.ndsp.groogy.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Adaptador de infraestructura para generacion, validacion y gestion de JWT con soporte para revocacion (Java 8).
 */
@Component
public class JwtTokenProviderAdapter implements TokenProviderPort {

    private static final String ROLES_CLAIM = "roles";

    private final SecretKey secretKey;
    private final long expirationMs;
    private final Set<String> revokedTokens = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private final Map<String, AuthToken> activeTokens = new ConcurrentHashMap<String, AuthToken>();

    public JwtTokenProviderAdapter(JwtProperties jwtProperties) {
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        this.expirationMs = jwtProperties.getExpirationMs();
    }

    @Override
    public AuthToken generateToken(UserAccount user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(expirationMs);

        String jwt = Jwts.builder()
                .setSubject(user.getUsername())
                .claim(ROLES_CLAIM, user.getRoles())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiresAt))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();

        AuthToken authToken = new AuthToken(jwt, user.getUsername(), user.getRoles(), now, expiresAt);
        activeTokens.put(jwt, authToken);
        return authToken;
    }

    @Override
    public Optional<AuthToken> validateAndParse(String rawToken) {
        if (rawToken == null || rawToken.trim().isEmpty() || isTokenRevoked(rawToken)) {
            return Optional.empty();
        }
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(rawToken)
                    .getBody();

            String subject = claims.getSubject();
            Instant issuedAt = claims.getIssuedAt() != null ? claims.getIssuedAt().toInstant() : Instant.now();
            Instant expiresAt = claims.getExpiration() != null ? claims.getExpiration().toInstant() : Instant.now();

            if (Instant.now().isAfter(expiresAt)) {
                activeTokens.remove(rawToken);
                return Optional.empty();
            }

            Object rawRoles = claims.get(ROLES_CLAIM);
            Set<String> roles = Collections.emptySet();
            if (rawRoles instanceof Collection<?>) {
                Collection<?> collection = (Collection<?>) rawRoles;
                roles = collection.stream()
                        .map(String::valueOf)
                        .collect(Collectors.toSet());
            }

            return Optional.of(new AuthToken(rawToken, subject, roles, issuedAt, expiresAt));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    @Override
    public void revokeToken(String rawToken) {
        if (rawToken != null) {
            revokedTokens.add(rawToken);
            activeTokens.remove(rawToken);
        }
    }

    @Override
    public void revokeTokensByUser(String username) {
        if (username == null) {
            return;
        }
        List<String> tokensToRevoke = new ArrayList<String>();
        for (Map.Entry<String, AuthToken> entry : activeTokens.entrySet()) {
            if (username.equalsIgnoreCase(entry.getValue().getSubject())) {
                tokensToRevoke.add(entry.getKey());
            }
        }
        for (String token : tokensToRevoke) {
            revokeToken(token);
        }
    }

    @Override
    public boolean isTokenRevoked(String rawToken) {
        return rawToken != null && revokedTokens.contains(rawToken);
    }

    @Override
    public List<AuthToken> getActiveTokens() {
        // Limpiar expirados
        Instant now = Instant.now();
        List<String> expired = new ArrayList<String>();
        for (Map.Entry<String, AuthToken> entry : activeTokens.entrySet()) {
            if (now.isAfter(entry.getValue().getExpiresAt())) {
                expired.add(entry.getKey());
            }
        }
        for (String t : expired) {
            activeTokens.remove(t);
        }
        return new ArrayList<AuthToken>(activeTokens.values());
    }
}
