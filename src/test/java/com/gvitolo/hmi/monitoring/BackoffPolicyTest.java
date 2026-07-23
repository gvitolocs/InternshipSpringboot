package com.gvitolo.hmi.monitoring;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class BackoffPolicyTest {
    private final BackoffPolicy policy = new BackoffPolicy(Duration.ofSeconds(2), Duration.ofSeconds(30));

    @Test
    void growsExponentiallyAndCapsAtMaximumDelay() {
        assertThat(policy.delayForFailures(0)).isEqualTo(Duration.ZERO);
        assertThat(policy.delayForFailures(1)).isEqualTo(Duration.ofSeconds(2));
        assertThat(policy.delayForFailures(2)).isEqualTo(Duration.ofSeconds(4));
        assertThat(policy.delayForFailures(3)).isEqualTo(Duration.ofSeconds(8));
        assertThat(policy.delayForFailures(99)).isEqualTo(Duration.ofSeconds(30));
    }
}
