package com.ndsp.groogy.application.usecase;

import com.ndsp.groogy.domain.port.IpAccessValidatorPort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Caso de uso para el usuario normal en index.html:
 * Recibe un texto/nombre y compone "Hola ${texto}", deduciendo si es ADMIN o USER por IP o usuario autenticado por Login.
 */
@Service
public class GreetUserUseCase {

    private final IpAccessValidatorPort ipAccessValidator;

    public GreetUserUseCase(IpAccessValidatorPort ipAccessValidator) {
        this.ipAccessValidator = ipAccessValidator;
    }

    public Map<String, Object> execute(String text, String clientIp, String authenticatedUser) {
        String role = "USER";
        if (ipAccessValidator.isIpAllowedForAdmin(clientIp)) {
            role = "ADMIN";
        }

        String input = (text != null && !text.trim().isEmpty())
                ? text.trim()
                : (authenticatedUser != null ? authenticatedUser : "Usuario");

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("greeting", "Hola " + input);
        result.put("clientIp", clientIp);
        result.put("role", role);
        result.put("authenticatedUser", authenticatedUser);
        result.put("timestamp", Instant.now().toString());
        return result;
    }
}
