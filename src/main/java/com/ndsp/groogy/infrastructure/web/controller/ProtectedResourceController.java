package com.ndsp.groogy.infrastructure.web.controller;

import com.ndsp.groogy.application.usecase.GetProtectedDataUseCase;
import com.ndsp.groogy.domain.port.RateLimiterPort;
import com.ndsp.groogy.infrastructure.security.service.ClientIpResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Map;

/**
 * Controlador de recursos protegidos por IP Whitelist + JWT + Rate Limit (Java 8).
 */
@RestController
@RequestMapping("/api/protected")
public class ProtectedResourceController {

    private final GetProtectedDataUseCase getProtectedDataUseCase;
    private final ClientIpResolver clientIpResolver;
    private final RateLimiterPort rateLimiter;

    public ProtectedResourceController(
            GetProtectedDataUseCase getProtectedDataUseCase,
            ClientIpResolver clientIpResolver,
            RateLimiterPort rateLimiter
    ) {
        this.getProtectedDataUseCase = getProtectedDataUseCase;
        this.clientIpResolver = clientIpResolver;
        this.rateLimiter = rateLimiter;
    }

    @GetMapping("/data")
    public ResponseEntity<Map<String, Object>> getProtectedData(
            Authentication authentication,
            HttpServletRequest request
    ) {
        String clientIp = clientIpResolver.resolve(request);
        Map<String, Object> result = getProtectedDataUseCase.execute(authentication.getName(), clientIp);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/reset-bucket")
    public ResponseEntity<Map<String, String>> resetMyRateLimit(
            Authentication authentication,
            HttpServletRequest request
    ) {
        String clientIp = clientIpResolver.resolve(request);
        String bucketKey = "jwt:" + authentication.getName() + "|ip:" + clientIp;
        rateLimiter.reset(bucketKey);
        return ResponseEntity.ok(Collections.singletonMap(
                "message", "Rate limit reiniciado para el usuario " + authentication.getName()
        ));
    }
}
