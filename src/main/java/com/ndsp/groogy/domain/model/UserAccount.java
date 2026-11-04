package com.ndsp.groogy.domain.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad de dominio inmutable que representa un usuario autenticable (Java 8).
 */
public final class UserAccount {

    private final String username;
    private final String passwordHash;
    private final Set<String> roles;

    public UserAccount(String username, String passwordHash, Set<String> roles) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.roles = roles != null ? Collections.unmodifiableSet(new HashSet<String>(roles)) : Collections.<String>emptySet();
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Set<String> getRoles() {
        return roles;
    }
}
