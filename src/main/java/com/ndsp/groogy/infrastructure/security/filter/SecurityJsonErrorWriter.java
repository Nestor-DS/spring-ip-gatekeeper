package com.ndsp.groogy.infrastructure.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ndsp.groogy.infrastructure.web.dto.ApiErrorResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Escribe respuestas de error JSON uniformes directamente desde los filtros de seguridad (Java 8).
 */
@Component
public class SecurityJsonErrorWriter {

    private final ObjectMapper objectMapper;

    public SecurityJsonErrorWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void writeError(
            HttpServletRequest request,
            HttpServletResponse response,
            int httpStatus,
            String errorTitle,
            String message,
            String clientIp
    ) throws IOException {
        response.setStatus(httpStatus);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ApiErrorResponse payload = ApiErrorResponse.of(
                httpStatus,
                errorTitle,
                message,
                request.getRequestURI(),
                clientIp
        );

        response.getWriter().write(objectMapper.writeValueAsString(payload));
    }
}
