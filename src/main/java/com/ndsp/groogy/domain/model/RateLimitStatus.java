package com.ndsp.groogy.domain.model;

/**
 * Value Object inmutable con el resultado de una verificacion de Rate Limit (Java 8).
 */
public final class RateLimitStatus {

    private final boolean allowed;
    private final long remainingTokens;
    private final long retryAfterSeconds;
    private final long capacity;

    public RateLimitStatus(boolean allowed, long remainingTokens, long retryAfterSeconds, long capacity) {
        this.allowed = allowed;
        this.remainingTokens = remainingTokens;
        this.retryAfterSeconds = retryAfterSeconds;
        this.capacity = capacity;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public long getRemainingTokens() {
        return remainingTokens;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }

    public long getCapacity() {
        return capacity;
    }
}
