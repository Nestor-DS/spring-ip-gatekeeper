package com.ndsp.groogy.domain.port;

import com.ndsp.groogy.domain.model.AuthToken;
import com.ndsp.groogy.domain.model.UserAccount;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de dominio para la emision, validacion y gestion administrativa de tokens JWT y revocaciones.
 */
public interface TokenProviderPort {

    AuthToken generateToken(UserAccount user);

    Optional<AuthToken> validateAndParse(String rawToken);

    void revokeToken(String rawToken);

    void revokeTokensByUser(String username);

    boolean isTokenRevoked(String rawToken);

    List<AuthToken> getActiveTokens();
}
