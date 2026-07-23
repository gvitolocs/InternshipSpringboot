package com.gvitolo.hmi.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmiPropertiesTest {
    @Test
    void rejectsMaximumReconnectDelayBelowInitialDelay() {
        assertThatThrownBy(() -> new HmiProperties.ModbusProperties(
                "127.0.0.1",
                Duration.ofSeconds(1),
                Duration.ofSeconds(10),
                Duration.ofSeconds(5)
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maximumReconnectDelay");
    }
}
