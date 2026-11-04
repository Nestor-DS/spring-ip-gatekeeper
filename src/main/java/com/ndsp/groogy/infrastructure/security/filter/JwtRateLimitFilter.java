package com.ndsp.groogy.infrastructure.security.filter;

import com.ndsp.groogy.domain.model.RateLimitStatus;
import com.ndsp.groogy.domain.port.RateLimiterPort;
import com.ndsp.groogy.infrastructure.config.RateLimitProperties;
import com.ndsp.groogy.infrastructure.security.service.ClientIpResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filtro 3: Aplica Rate Limiting en los paths configurados (Java 8).
 * Si hay token JWT se aplica por "jwt:user|ip:ip", y si no requiere login se aplica por "ip:ip".
 * Expone cabeceras estandar X-Rate-Limit-Limit, X-Rate-Limit-Remaining y Retry-After.
 */
@Component
public class JwtRateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtRateLimitFilter.class);
    private static final String HEADER_LIMIT = "X-Rate-Limit-Limit";
    private static final String HEADER_REMAINING = "X-Rate-Limit-Remaining";
    private static final String HEADER_RETRY_AFTER = "Retry-After";

    private final RateLimiterPort rateLimiter;
    private final RateLimitProperties properties;
    private final ClientIpResolver clientIpResolver;
    private final SecurityJsonErrorWriter errorWriter;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtRateLimitFilter(
            RateLimiterPort rateLimiter,
            RateLimitProperties properties,
            ClientIpResolver clientIpResolver,
            SecurityJsonErrorWriter errorWriter
    ) {
        this.rateLimiter = rateLimiter;
        this.properties = properties;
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
        if (!isRateLimitedPath(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = clientIpResolver.resolve(request);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String bucketKey;

        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            bucketKey = "jwt:" + auth.getName() + "|ip:" + clientIp;
        } else {
            bucketKey = "ip:" + clientIp;
        }

        RateLimitStatus status = rateLimiter.tryConsume(bucketKey);

        response.setHeader(HEADER_LIMIT, String.valueOf(status.getCapacity()));
        response.setHeader(HEADER_REMAINING, String.valueOf(status.getRemainingTokens()));

        if (!status.isAllowed()) {
            response.setHeader(HEADER_RETRY_AFTER, String.valueOf(status.getRetryAfterSeconds()));
            log.warn("Rate Limit excedido para clave '{}' en path '{}'", bucketKey, requestPath);
            errorWriter.writeError(
                    request,
                    response,
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    "TOO_MANY_REQUESTS",
                    "Has excedido el límite de " + status.getCapacity() + " peticiones permitidas. Intenta nuevamente en "
                            + status.getRetryAfterSeconds() + " segundos.",
                    clientIp
            );
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isRateLimitedPath(String requestPath) {
        if (!properties.isEnabled() || requestPath == null) {
            return false;
        }
        for (String pattern : properties.getProtectedPaths()) {
            if (pathMatcher.match(pattern.trim(), requestPath)) {
                return true;
            }
        }
        return false;
    }
}
