package com.ndsp.groogy.domain.exception;

/**
 * Excepcion de dominio cuando las credenciales de acceso son invalidas.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
