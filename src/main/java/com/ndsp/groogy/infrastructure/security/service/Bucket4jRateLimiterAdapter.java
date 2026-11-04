package com.ndsp.groogy.infrastructure.security.service;

import com.ndsp.groogy.domain.model.RateLimitStatus;
import com.ndsp.groogy.domain.port.RateLimiterPort;
import com.ndsp.groogy.infrastructure.config.RateLimitProperties;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Adaptador de infraestructura que implementa Rate Limiting por clave (usuario del JWT) usando Bucket4j 7.6.0 (Java 8).
 */
@Component
public class Bucket4jRateLimiterAdapter implements RateLimiterPort {

    private final RateLimitProperties properties;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<String, Bucket>();

    public Bucket4jRateLimiterAdapter(RateLimitProperties properties) {
        this.properties = properties;
    }

    @Override
    public RateLimitStatus tryConsume(String key) {
        if (!properties.isEnabled()) {
            return new RateLimitStatus(true, properties.getCapacity(), 0, properties.getCapacity());
        }

        Bucket bucket = buckets.computeIfAbsent(key, this::createNewBucket);
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            return new RateLimitStatus(
                    true,
                    probe.getRemainingTokens(),
                    0,
                    properties.getCapacity()
            );
        }

        long waitForRefillSeconds = Math.max(1L, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()));
        return new RateLimitStatus(
                false,
                0,
                waitForRefillSeconds,
                properties.getCapacity()
        );
    }

    @Override
    public void reset(String key) {
        if (key != null) {
            buckets.remove(key);
        }
    }

    private Bucket createNewBucket(String key) {
        Refill refill = Refill.intervally(
                properties.getRefillTokens(),
                Duration.ofSeconds(properties.getRefillPeriodSeconds())
        );
        Bandwidth limit = Bandwidth.classic(properties.getCapacity(), refill);
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
