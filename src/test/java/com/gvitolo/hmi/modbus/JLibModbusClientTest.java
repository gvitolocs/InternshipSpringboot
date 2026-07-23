package com.gvitolo.hmi.modbus;

import com.gvitolo.hmi.TestFixtures;
import com.gvitolo.hmi.machine.MachineSensorValues;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JLibModbusClientTest {
    @Test
    void mapsRegistersAndCoilsUsingReferenceOffsets() {
        MachineSensorValues values = JLibModbusClient.toSensorValues(
                TestFixtures.machine("CS879"),
                new int[]{3420, 61250, 0},
                new boolean[]{true, false, true}
        );

        assertThat(values.running()).isTrue();
        assertThat(values.alarm1()).isFalse();
        assertThat(values.alarm2()).isTrue();
        assertThat(values.velocity()).isEqualTo(3.42);
        assertThat(values.temperature()).isEqualTo(61.25);
        assertThat(values.simulated()).isFalse();
    }

    @Test
    void rejectsShortRegisterReads() {
        assertThatThrownBy(() -> JLibModbusClient.toSensorValues(
                TestFixtures.machine("CS879"),
                new int[]{3420},
                new boolean[]{true, false, false}
        )).isInstanceOf(ModbusCommunicationException.class)
                .hasMessageContaining("holding registers");
    }

    @Test
    void rejectsShortCoilReads() {
        assertThatThrownBy(() -> JLibModbusClient.toSensorValues(
                TestFixtures.machine("CS879"),
                new int[]{3420, 61250, 0},
                new boolean[]{true, false}
        )).isInstanceOf(ModbusCommunicationException.class)
                .hasMessageContaining("coils");
    }
}
