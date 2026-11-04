package com.ndsp.groogy.infrastructure.web.controller;

import com.ndsp.groogy.domain.port.IpAccessValidatorPort;
import com.ndsp.groogy.infrastructure.config.RateLimitProperties;
import com.ndsp.groogy.infrastructure.security.service.ClientIpResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controlador publico para que el front-end detecte la IP actual, su rol y estado de autorizacion.
 */
@RestController
@RequestMapping("/api/public")
public class PublicConfigInfoController {

    private final IpAccessValidatorPort ipAccessValidator;
    private final RateLimitProperties rateLimitProperties;
    private final ClientIpResolver clientIpResolver;

    public PublicConfigInfoController(
            IpAccessValidatorPort ipAccessValidator,
            RateLimitProperties rateLimitProperties,
            ClientIpResolver clientIpResolver
    ) {
        this.ipAccessValidator = ipAccessValidator;
        this.rateLimitProperties = rateLimitProperties;
        this.clientIpResolver = clientIpResolver;
    }

    @GetMapping("/config-info")
    public ResponseEntity<Map<String, Object>> getConfigInfo(HttpServletRequest request) {
        String currentIp = clientIpResolver.resolve(request);
        boolean isProtectedAllowed = ipAccessValidator.isIpAllowedForProtectedPaths(currentIp);
        boolean isAdminAllowed = ipAccessValidator.isIpAllowedForAdmin(currentIp);

        // Rol deducido directamente por la IP (sin loggeo)
        String role = "UNRECOGNIZED";
        if (isAdminAllowed) {
            role = "ADMIN";
        } else if (isProtectedAllowed) {
            role = "USER";
        }

        Map<String, Object> rateLimitInfo = new LinkedHashMap<String, Object>();
        rateLimitInfo.put("enabled", rateLimitProperties.isEnabled());
        rateLimitInfo.put("capacity", rateLimitProperties.getCapacity());
        rateLimitInfo.put("refillTokens", rateLimitProperties.getRefillTokens());
        rateLimitInfo.put("refillPeriodSeconds", rateLimitProperties.getRefillPeriodSeconds());
        rateLimitInfo.put("protectedPaths", rateLimitProperties.getProtectedPaths());

        Map<String, Object> response = new LinkedHashMap<String, Object>();
        response.put("detectedClientIp", currentIp);
        response.put("isCurrentIpAllowed", isProtectedAllowed);
        response.put("isAdminAllowed", isAdminAllowed);
        response.put("role", role);
        response.put("allowedIps", ipAccessValidator.getAllowedIps());
        response.put("ipProtectedPaths", ipAccessValidator.getProtectedPaths());
        response.put("rateLimit", rateLimitInfo);

        return ResponseEntity.ok(response);
    }
}
