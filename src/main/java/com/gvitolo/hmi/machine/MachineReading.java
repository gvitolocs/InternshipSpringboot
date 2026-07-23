package com.gvitolo.hmi.machine;

import java.time.Instant;
import java.util.Objects;

public record MachineReading(
        String machineId,
        boolean running,
        boolean alarm1,
        boolean alarm2,
        long totalCounter,
        long dailyCounter,
        double velocity,
        double temperature,
        Instant recordedAt
) {
    public MachineReading {
        if (machineId == null || machineId.isBlank()) {
            throw new IllegalArgumentException("machineId must not be blank");
        }
        if (totalCounter < 0 || dailyCounter < 0) {
            throw new IllegalArgumentException("Counters must not be negative");
        }
        recordedAt = Objects.requireNonNull(recordedAt, "recordedAt");
    }
}
