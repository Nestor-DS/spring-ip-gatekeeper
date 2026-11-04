package com.ndsp.groogy.application.usecase;

import com.ndsp.groogy.domain.model.AuthToken;
import com.ndsp.groogy.domain.model.UserAccount;
import com.ndsp.groogy.domain.port.TokenProviderPort;
import com.ndsp.groogy.domain.port.UserRepositoryPort;
import com.ndsp.groogy.infrastructure.web.dto.AdminTokenViewDto;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Caso de uso para dar de alta usuarios, listar tokens activos formateados y revocar JWTs desde la seccion admin (Java 8).
 */
@Service
public class AdminUserManagementUseCase {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.systemDefault());

    private final UserRepositoryPort userRepository;
    private final TokenProviderPort tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AdminUserManagementUseCase(
            UserRepositoryPort userRepository,
            TokenProviderPort tokenProvider,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerUser(String username, String rawPassword, Set<String> roles) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío");
        }
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("El usuario '" + username + "' ya existe en el sistema.");
        }

        Set<String> assignedRoles = (roles != null && !roles.isEmpty())
                ? roles
                : Collections.singleton("ROLE_USER");

        UserAccount newUser = new UserAccount(
                username.trim().toLowerCase(),
                passwordEncoder.encode(rawPassword),
                new HashSet<String>(assignedRoles)
        );
        userRepository.saveUser(newUser);
    }

    public List<UserAccount> listUsers() {
        return userRepository.findAll();
    }

    public List<AdminTokenViewDto> listActiveTokens() {
        List<AuthToken> tokens = tokenProvider.getActiveTokens();
        List<AdminTokenViewDto> dtos = new ArrayList<AdminTokenViewDto>();

        for (AuthToken t : tokens) {
            String raw = t.getToken();
            String preview = (raw != null && raw.length() > 24)
                    ? raw.substring(0, 24) + "..."
                    : raw;

            String username = (t.getSubject() != null && !t.getSubject().isEmpty())
                    ? t.getSubject()
                    : "Desconocido";

            long issuedMs = t.getIssuedAt() != null ? t.getIssuedAt().toEpochMilli() : System.currentTimeMillis();
            long expiresMs = t.getExpiresAt() != null ? t.getExpiresAt().toEpochMilli() : System.currentTimeMillis();

            String issuedStr = t.getIssuedAt() != null ? FORMATTER.format(t.getIssuedAt()) : "-";
            String expiresStr = t.getExpiresAt() != null ? FORMATTER.format(t.getExpiresAt()) : "-";

            dtos.add(new AdminTokenViewDto(
                    raw,
                    preview,
                    username,
                    t.getRoles(),
                    issuedMs,
                    expiresMs,
                    issuedStr,
                    expiresStr
            ));
        }

        return dtos;
    }

    public void revokeToken(String token) {
        tokenProvider.revokeToken(token);
    }

    public void revokeUserTokens(String username) {
        tokenProvider.revokeTokensByUser(username);
    }
}
