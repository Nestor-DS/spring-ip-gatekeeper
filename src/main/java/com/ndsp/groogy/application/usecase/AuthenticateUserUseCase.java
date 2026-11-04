package com.ndsp.groogy.application.usecase;

import com.ndsp.groogy.domain.exception.InvalidCredentialsException;
import com.ndsp.groogy.domain.model.AuthToken;
import com.ndsp.groogy.domain.model.UserAccount;
import com.ndsp.groogy.domain.port.TokenProviderPort;
import com.ndsp.groogy.domain.port.UserRepositoryPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Caso de uso para autenticar un usuario y generar su JWT (Java 8).
 */
@Service
public class AuthenticateUserUseCase {

    private final UserRepositoryPort userRepository;
    private final TokenProviderPort tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthenticateUserUseCase(
            UserRepositoryPort userRepository,
            TokenProviderPort tokenProvider,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthToken execute(String username, String rawPassword) {
        UserAccount user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("Usuario o contrasena incorrectos."));

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Usuario o contrasena incorrectos.");
        }

        return tokenProvider.generateToken(user);
    }
}
