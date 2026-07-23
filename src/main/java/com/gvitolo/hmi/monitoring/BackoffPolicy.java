package com.gvitolo.hmi.monitoring;

import java.time.Duration;

public record BackoffPolicy(Duration initialDelay, Duration maximumDelay) {
    public BackoffPolicy {
        if (initialDelay.isNegative() || initialDelay.isZero()) {
            throw new IllegalArgumentException("initialDelay must be positive");
        }
        if (maximumDelay.compareTo(initialDelay) < 0) {
            throw new IllegalArgumentException("maximumDelay must be >= initialDelay");
        }
    }

    public Duration delayForFailures(int failures) {
        if (failures <= 0) {
            return Duration.ZERO;
        }
        long multiplier = 1L << Math.min(failures - 1, 30);
        Duration candidate;
        try {
            candidate = initialDelay.multipliedBy(multiplier);
        } catch (ArithmeticException e) {
            candidate = maximumDelay;
        }
        return candidate.compareTo(maximumDelay) > 0 ? maximumDelay : candidate;
    }
}
