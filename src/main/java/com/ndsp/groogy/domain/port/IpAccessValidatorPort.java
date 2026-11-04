package com.ndsp.groogy.domain.port;

import java.util.List;

/**
 * Puerto de dominio para validar si una direccion IP esta autorizada a acceder a una ruta o panel de admin.
 */
public interface IpAccessValidatorPort {

    boolean isPathProtected(String requestPath);

    boolean isAdminPath(String requestPath);

    boolean isIpAllowedForProtectedPaths(String clientIp);

    boolean isIpAllowedForAdmin(String clientIp);

    List<String> getAllowedIps();

    List<String> getAdminAllowedIps();

    List<String> getProtectedPaths();
}
