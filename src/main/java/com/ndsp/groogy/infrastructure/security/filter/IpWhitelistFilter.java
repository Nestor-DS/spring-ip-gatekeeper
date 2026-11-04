package com.ndsp.groogy.infrastructure.security.filter;

import com.ndsp.groogy.domain.port.IpAccessValidatorPort;
import com.ndsp.groogy.domain.port.IpManagementPort;
import com.ndsp.groogy.infrastructure.security.service.ClientIpResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filtro 1: Valida reglas de IP para paths de Admin y paths protegidos generales (Java 8).
 * Si la IP no está en whitelist pero el usuario se autenticó por Login (JWT válido), se le concede paso.
 */
@Component
public class IpWhitelistFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(IpWhitelistFilter.class);

    private final IpAccessValidatorPort ipAccessValidator;
    private final IpManagementPort ipManagement;
    private final ClientIpResolver clientIpResolver;
    private final SecurityJsonErrorWriter errorWriter;

    public IpWhitelistFilter(
            IpAccessValidatorPort ipAccessValidator,
            IpManagementPort ipManagement,
            ClientIpResolver clientIpResolver,
            SecurityJsonErrorWriter errorWriter
    ) {
        this.ipAccessValidator = ipAccessValidator;
        this.ipManagement = ipManagement;
        this.clientIpResolver = clientIpResolver;
        this.errorWriter = errorWriter;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestPath = request.getServletPath();
        String clientIp = clientIpResolver.resolve(request);

        // 1. REGLA EXCLUSIVA DE ADMIN: Solo pueden acceder las IPs de 'security.admin.allowed-ips'
        if (ipAccessValidator.isAdminPath(requestPath)) {
            if (!ipAccessValidator.isIpAllowedForAdmin(clientIp)) {
                log.warn("Intento de acceso NO AUTORIZADO al panel de Admin desde IP: {}, Path: {}", clientIp, requestPath);
                ipManagement.recordClientActivity(clientIp, null, requestPath, false);
                errorWriter.writeError(
                        request,
                        response,
                        HttpStatus.FORBIDDEN.value(),
                        "ADMIN_IP_FORBIDDEN",
                        "Acceso denegado al área de administración. Tu IP '" + clientIp + "' no está autorizada en 'security.admin.allowed-ips'.",
                        clientIp
                );
                return;
            }
            ipManagement.recordClientActivity(clientIp, "Admin", requestPath, true);
            filterChain.doFilter(request, response);
            return;
        }

        // 2. REGLA DE PATHS PROTEGIDOS GENERALES
        // Se permite el acceso si la IP está autorizada O si el usuario presentó un JWT autenticado
        if (ipAccessValidator.isPathProtected(requestPath)) {
            boolean ipAllowed = ipAccessValidator.isIpAllowedForProtectedPaths(clientIp);
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean hasValidJwt = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()));

            if (!ipAllowed && !hasValidJwt) {
                log.warn("Acceso bloqueado por IP Whitelist. IP: {}, Path: {}", clientIp, requestPath);
                ipManagement.recordClientActivity(clientIp, null, requestPath, false);
                errorWriter.writeError(
                        request,
                        response,
                        HttpStatus.FORBIDDEN.value(),
                        "IP_NOT_ALLOWED",
                        "Usuario no reconocido: Tu IP '" + clientIp + "' no tiene permiso para acceder. Puedes solicitar acceso o iniciar sesión.",
                        clientIp
                );
                return;
            }
        }

        // Registrar actividad válida
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()))
                ? auth.getName()
                : null;

        ipManagement.recordClientActivity(clientIp, username, requestPath, true);
        filterChain.doFilter(request, response);
    }
}
