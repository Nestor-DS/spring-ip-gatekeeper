package com.ndsp.groogy.infrastructure.config;

import com.ndsp.groogy.infrastructure.security.filter.IpWhitelistFilter;
import com.ndsp.groogy.infrastructure.security.filter.JwtAuthenticationFilter;
import com.ndsp.groogy.infrastructure.security.filter.JwtRateLimitFilter;
import com.ndsp.groogy.infrastructure.security.filter.SecurityJsonErrorWriter;
import com.ndsp.groogy.infrastructure.security.service.ClientIpResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Cadena de seguridad Spring Boot 2.7 (Java 8).
 * El orden es:
 * 1. JwtAuthenticationFilter: si viene Authorization: Bearer <token>, lo autentica en SecurityContext.
 * 2. IpWhitelistFilter: comprueba si la IP está autorizada O si ya tiene JWT autenticado.
 * 3. JwtRateLimitFilter: aplica limitación por JWT/IP.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            IpWhitelistFilter ipWhitelistFilter,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtRateLimitFilter jwtRateLimitFilter,
            final SecurityJsonErrorWriter errorWriter,
            final ClientIpResolver clientIpResolver
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                errorWriter.writeError(
                                        request,
                                        response,
                                        HttpStatus.UNAUTHORIZED.value(),
                                        "UNAUTHORIZED",
                                        "Se requiere un token JWT válido para consumir este recurso.",
                                        clientIpResolver.resolve(request)
                                )
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                errorWriter.writeError(
                                        request,
                                        response,
                                        HttpStatus.FORBIDDEN.value(),
                                        "FORBIDDEN",
                                        "No tienes permisos suficientes para acceder a este recurso.",
                                        clientIpResolver.resolve(request)
                                )
                        )
                )
                .authorizeRequests(auth -> auth
                        // Frontend estático y recursos públicos (login y solicitudes de acceso permitidas para cualquier IP)
                        .antMatchers(
                                "/",
                                "/index.html",
                                "/admin.html",
                                "/css/**",
                                "/js/**",
                                "/favicon.ico",
                                "/api/public/**",
                                "/api/auth/**",
                                "/api/greeting/**"
                        ).permitAll()
                        // La proteccion de IP para /admin/** y /api/admin/** se ejecuta en IpWhitelistFilter
                        .antMatchers("/admin/**", "/api/admin/**").permitAll()
                        // Endpoints que requieren JWT autenticado si son estrictos
                        .antMatchers("/api/protected/**").authenticated()
                        .anyRequest().permitAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(ipWhitelistFilter, JwtAuthenticationFilter.class)
                .addFilterAfter(jwtRateLimitFilter, IpWhitelistFilter.class);

        return http.build();
    }
}
