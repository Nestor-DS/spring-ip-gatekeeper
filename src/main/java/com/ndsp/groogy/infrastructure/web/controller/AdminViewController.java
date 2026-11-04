package com.ndsp.groogy.infrastructure.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Mapeo de la vista del Panel de Administracion al path directo /admin
 * Nota: El filtro IpWhitelistFilter intercepta /admin/** y permite solo a 'security.admin.allowed-ips'.
 */
@Controller
public class AdminViewController {

    @GetMapping("/admin")
    public String adminPage() {
        return "forward:/admin.html";
    }
}
