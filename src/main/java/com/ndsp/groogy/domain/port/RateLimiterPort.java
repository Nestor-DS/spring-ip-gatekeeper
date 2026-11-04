package com.ndsp.groogy.domain.port;

import com.ndsp.groogy.domain.model.RateLimitStatus;

/**
 * Puerto de dominio para controlar el limite de peticiones (Rate Limit) asociado a una clave (ej. subject del JWT).
 */
public interface RateLimiterPort {

    RateLimitStatus tryConsume(String key);

    void reset(String key);
}
