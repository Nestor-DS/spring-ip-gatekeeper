package com.ndsp.groogy.infrastructure.web.controller;

import com.ndsp.groogy.application.usecase.AuthenticateUserUseCase;
import com.ndsp.groogy.domain.model.AuthToken;
import com.ndsp.groogy.infrastructure.web.dto.LoginRequest;
import com.ndsp.groogy.infrastructure.web.dto.LoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * Controlador REST para emitir tokens JWT (Java 8).
 * Nota: Esta ruta tambien pasa por IpWhitelistFilter segun application.properties (/api/auth/**).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticateUserUseCase authenticateUserUseCase;

    public AuthController(AuthenticateUserUseCase authenticateUserUseCase) {
        this.authenticateUserUseCase = authenticateUserUseCase;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthToken authToken = authenticateUserUseCase.execute(request.getUsername(), request.getPassword());
        LoginResponse response = new LoginResponse(
                authToken.getToken(),
                "Bearer",
                authToken.getSubject(),
                authToken.getRoles(),
                authToken.getIssuedAt(),
                authToken.getExpiresAt()
        );
        return ResponseEntity.ok(response);
    }
}
