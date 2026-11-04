package com.ndsp.groogy.infrastructure.security.service;

import com.ndsp.groogy.domain.model.UserAccount;
import com.ndsp.groogy.domain.port.UserRepositoryPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador en memoria de repositorio de usuarios, con soporte para registrar nuevos usuarios dinamicamente (Java 8).
 */
@Repository
public class InMemoryUserRepositoryAdapter implements UserRepositoryPort {

    private final Map<String, UserAccount> users = new ConcurrentHashMap<String, UserAccount>();

    public InMemoryUserRepositoryAdapter(PasswordEncoder passwordEncoder) {
        users.put(
                "admin",
                new UserAccount(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        new HashSet<String>(Arrays.asList("ROLE_ADMIN", "ROLE_USER"))
                )
        );
        users.put(
                "developer",
                new UserAccount(
                        "developer",
                        passwordEncoder.encode("dev123"),
                        new HashSet<String>(Collections.singletonList("ROLE_USER"))
                )
        );
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(users.get(username.trim().toLowerCase()));
    }

    @Override
    public void saveUser(UserAccount user) {
        if (user != null && user.getUsername() != null) {
            users.put(user.getUsername().trim().toLowerCase(), user);
        }
    }

    @Override
    public List<UserAccount> findAll() {
        return new ArrayList<UserAccount>(users.values());
    }

    @Override
    public boolean existsByUsername(String username) {
        if (username == null) {
            return false;
        }
        return users.containsKey(username.trim().toLowerCase());
    }
}
