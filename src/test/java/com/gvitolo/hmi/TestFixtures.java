package com.gvitolo.hmi;

import com.gvitolo.hmi.config.HmiProperties;
import com.gvitolo.hmi.machine.MachineDefinition;
import com.gvitolo.hmi.machine.MachineReading;
import com.gvitolo.hmi.machine.MachineSensorValues;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

public final class TestFixtures {
    private TestFixtures() {
    }

    public static HmiProperties properties() {
        return new HmiProperties(
                Duration.ofSeconds(1),
                ZoneId.of("UTC"),
                new HmiProperties.ModbusProperties(
                        "127.0.0.1",
                        Duration.ofSeconds(1),
                        Duration.ofSeconds(2),
                        Duration.ofSeconds(30)
                ),
                List.of(
                        machineProperties("CS879", 1502),
                        machineProperties("CS880", 1503),
                        machineProperties("CS881", 1504)
                )
        );
    }

    public static HmiProperties.MachineProperties machineProperties(String id, int port) {
        return new HmiProperties.MachineProperties(id, port, 1, 1, 3, 3, 3, 1000);
    }

    public static MachineDefinition machine(String id) {
        return new MachineDefinition(id, 1502, 1, 1, 3, 3, 3, 1000);
    }

    public static MachineSensorValues runningValues() {
        return new MachineSensorValues(true, false, false, 3.2, 61.4, true);
    }

    public static MachineReading reading(String machineId, Instant recordedAt) {
        return new MachineReading(machineId, true, false, false, 9, 4, 3.2, 61.4, recordedAt);
    }
}
