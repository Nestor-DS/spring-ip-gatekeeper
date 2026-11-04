package com.ndsp.groogy.infrastructure.web.controller;

import com.ndsp.groogy.application.usecase.RequestAccessUseCase;
import com.ndsp.groogy.domain.model.AccessRequest;
import com.ndsp.groogy.infrastructure.security.service.ClientIpResolver;
import com.ndsp.groogy.infrastructure.web.dto.AccessRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controlador público que permite a un usuario con IP no autorizada enviar solicitud de acceso al admin.
 * Aplica el límite de 1 solicitud cada 5 minutos por IP (configurable en properties).
 */
@RestController
@RequestMapping("/api/public/access-request")
public class AccessRequestController {

    private final RequestAccessUseCase requestAccessUseCase;
    private final ClientIpResolver clientIpResolver;

    public AccessRequestController(
            RequestAccessUseCase requestAccessUseCase,
            ClientIpResolver clientIpResolver
    ) {
        this.requestAccessUseCase = requestAccessUseCase;
        this.clientIpResolver = clientIpResolver;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> submitRequest(
            @Valid @RequestBody AccessRequestDto dto,
            HttpServletRequest request
    ) {
        String clientIp = clientIpResolver.resolve(request);
        AccessRequest accessRequest = requestAccessUseCase.execute(clientIp, dto.getRequestedBy(), dto.getJustification());

        Map<String, Object> response = new LinkedHashMap<String, Object>();
        response.put("message", "Solicitud de acceso enviada al administrador exitosamente.");
        response.put("requestId", accessRequest.getId());
        response.put("ipAddress", accessRequest.getIpAddress());
        response.put("requestedBy", accessRequest.getRequestedBy());
        response.put("status", accessRequest.getStatus().name());
        response.put("createdAt", accessRequest.getCreatedAt().toString());
        return ResponseEntity.ok(response);
    }
}
