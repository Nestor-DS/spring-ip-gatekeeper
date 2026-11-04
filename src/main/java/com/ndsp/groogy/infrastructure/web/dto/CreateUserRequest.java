package com.ndsp.groogy.infrastructure.web.dto;

import javax.validation.constraints.NotBlank;
import java.util.Set;

/**
 * DTO para crear nuevos usuarios desde el panel de administración (Java 8).
 */
public class CreateUserRequest {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    private Set<String> roles;

    public CreateUserRequest() {
    }

    public CreateUserRequest(String username, String password, Set<String> roles) {
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}
