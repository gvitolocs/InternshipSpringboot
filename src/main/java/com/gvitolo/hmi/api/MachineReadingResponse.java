package com.gvitolo.hmi.api;

import com.gvitolo.hmi.machine.MachineReading;

import java.time.Instant;

public record MachineReadingResponse(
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
    public static MachineReadingResponse from(MachineReading reading) {
        return new MachineReadingResponse(
                reading.machineId(),
                reading.running(),
                reading.alarm1(),
                reading.alarm2(),
                reading.totalCounter(),
                reading.dailyCounter(),
                reading.velocity(),
                reading.temperature(),
                reading.recordedAt()
        );
    }
}
