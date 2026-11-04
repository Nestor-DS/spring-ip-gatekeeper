package com.ndsp.groogy.infrastructure.web.controller;

import com.ndsp.groogy.application.usecase.AdminIpManagementUseCase;
import com.ndsp.groogy.application.usecase.AdminUserManagementUseCase;
import com.ndsp.groogy.domain.model.UserAccount;
import com.ndsp.groogy.domain.port.IpAccessValidatorPort;
import com.ndsp.groogy.infrastructure.config.AdminSecurityProperties;
import com.ndsp.groogy.infrastructure.security.service.ClientIpResolver;
import com.ndsp.groogy.infrastructure.web.dto.AdminTokenViewDto;
import com.ndsp.groogy.infrastructure.web.dto.CreateUserRequest;
import com.ndsp.groogy.infrastructure.web.dto.GrantIpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador de API exclusivo del Administrador (protegido estrictamente por security.admin.allowed-ips en IpWhitelistFilter).
 */
@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final AdminIpManagementUseCase adminIpManagement;
    private final AdminUserManagementUseCase adminUserManagement;
    private final IpAccessValidatorPort ipAccessValidator;
    private final AdminSecurityProperties adminSecurityProperties;
    private final ClientIpResolver clientIpResolver;

    public AdminApiController(
            AdminIpManagementUseCase adminIpManagement,
            AdminUserManagementUseCase adminUserManagement,
            IpAccessValidatorPort ipAccessValidator,
            AdminSecurityProperties adminSecurityProperties,
            ClientIpResolver clientIpResolver
    ) {
        this.adminIpManagement = adminIpManagement;
        this.adminUserManagement = adminUserManagement;
        this.ipAccessValidator = ipAccessValidator;
        this.adminSecurityProperties = adminSecurityProperties;
        this.clientIpResolver = clientIpResolver;
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview(HttpServletRequest request) {
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("adminIp", clientIpResolver.resolve(request));
        data.put("adminAllowedIps", ipAccessValidator.getAdminAllowedIps());
        data.put("configuredAllowedIps", ipAccessValidator.getAllowedIps());
        data.put("connectedClients", adminIpManagement.listConnectedClients());
        data.put("accessRequests", adminIpManagement.listRequests());
        data.put("dynamicGrants", adminIpManagement.listGrants());
        data.put("activeTokens", adminUserManagement.listActiveTokens());
        data.put("users", adminUserManagement.listUsers());
        data.put("cooldownMinutes", adminSecurityProperties.getAccessRequestCooldownMinutes());
        return ResponseEntity.ok(data);
    }

    // Gestion de IPs y Solicitudes
    @PostMapping("/ip/grant")
    public ResponseEntity<Map<String, String>> grantIpAccess(@RequestBody GrantIpRequest request) {
        adminIpManagement.grantAccess(request.getIpAddress(), request.getDurationMinutes(), request.getReason());
        return ResponseEntity.ok(Collections.singletonMap("message", "Acceso concedido exitosamente a " + request.getIpAddress()));
    }

    @PostMapping("/ip/block")
    public ResponseEntity<Map<String, String>> blockIp(
            @RequestParam("ip") String ip,
            @RequestParam(value = "reason", required = false) String reason
    ) {
        adminIpManagement.blockIp(ip, reason);
        return ResponseEntity.ok(Collections.singletonMap("message", "IP '" + ip + "' bloqueada correctamente"));
    }

    @PostMapping("/ip/unblock")
    public ResponseEntity<Map<String, String>> unblockIp(@RequestParam("ip") String ip) {
        adminIpManagement.unblockIp(ip);
        return ResponseEntity.ok(Collections.singletonMap("message", "IP '" + ip + "' desbloqueada"));
    }

    @PostMapping("/requests/{requestId}/approve")
    public ResponseEntity<Map<String, String>> approveRequest(
            @PathVariable("requestId") String requestId,
            @RequestParam(value = "durationMinutes", required = false) Long durationMinutes
    ) {
        adminIpManagement.approveRequest(requestId, durationMinutes);
        return ResponseEntity.ok(Collections.singletonMap("message", "Solicitud aprobada correctamente"));
    }

    @PostMapping("/requests/{requestId}/reject")
    public ResponseEntity<Map<String, String>> rejectRequest(
            @PathVariable("requestId") String requestId,
            @RequestParam(value = "block", defaultValue = "false") boolean block
    ) {
        adminIpManagement.rejectRequest(requestId, block);
        return ResponseEntity.ok(Collections.singletonMap("message", "Solicitud rechazada" + (block ? " y IP bloqueada" : "")));
    }

    // Gestion de Usuarios
    @PostMapping("/users")
    public ResponseEntity<Map<String, String>> createUser(@Valid @RequestBody CreateUserRequest request) {
        adminUserManagement.registerUser(request.getUsername(), request.getPassword(), request.getRoles());
        return ResponseEntity.ok(Collections.singletonMap("message", "Usuario '" + request.getUsername() + "' registrado exitosamente"));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserAccount>> listUsers() {
        return ResponseEntity.ok(adminUserManagement.listUsers());
    }

    // Gestion de Tokens JWT
    @GetMapping("/tokens")
    public ResponseEntity<List<AdminTokenViewDto>> listTokens() {
        return ResponseEntity.ok(adminUserManagement.listActiveTokens());
    }

    @DeleteMapping("/tokens")
    public ResponseEntity<Map<String, String>> revokeToken(@RequestParam("token") String token) {
        adminUserManagement.revokeToken(token);
        return ResponseEntity.ok(Collections.singletonMap("message", "Token JWT revocado exitosamente"));
    }

    @DeleteMapping("/tokens/user/{username}")
    public ResponseEntity<Map<String, String>> revokeUserTokens(@PathVariable("username") String username) {
        adminUserManagement.revokeUserTokens(username);
        return ResponseEntity.ok(Collections.singletonMap("message", "Todos los tokens del usuario '" + username + "' fueron revocados"));
    }

    @PostMapping("/cooldown")
    public ResponseEntity<Map<String, Object>> updateCooldown(@RequestParam("minutes") long minutes) {
        adminSecurityProperties.setAccessRequestCooldownMinutes(minutes);
        Map<String, Object> res = new LinkedHashMap<String, Object>();
        res.put("message", "Tiempo de cooldown actualizado a " + minutes + " minutos.");
        res.put("accessRequestCooldownMinutes", minutes);
        return ResponseEntity.ok(res);
    }
}
