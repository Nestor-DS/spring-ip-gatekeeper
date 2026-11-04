package com.ndsp.groogy.infrastructure.web.controller;

import com.ndsp.groogy.application.usecase.GreetUserUseCase;
import com.ndsp.groogy.infrastructure.security.service.ClientIpResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Controlador para index.html:
 * Recibe un texto y devuelve "Hola ${texto}".
 * Permite acceso si la IP está en whitelist O si el usuario viene autenticado con JWT de login.
 */
@RestController
@RequestMapping("/api/greeting")
public class GreetingController {

    private final GreetUserUseCase greetUserUseCase;
    private final ClientIpResolver clientIpResolver;

    public GreetingController(GreetUserUseCase greetUserUseCase, ClientIpResolver clientIpResolver) {
        this.greetUserUseCase = greetUserUseCase;
        this.clientIpResolver = clientIpResolver;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> greet(
            @RequestParam(value = "text", required = false) String text,
            Authentication authentication,
            HttpServletRequest request
    ) {
        String clientIp = clientIpResolver.resolve(request);
        String username = (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal()))
                ? authentication.getName()
                : null;

        Map<String, Object> result = greetUserUseCase.execute(text, clientIp, username);
        return ResponseEntity.ok(result);
    }
}
