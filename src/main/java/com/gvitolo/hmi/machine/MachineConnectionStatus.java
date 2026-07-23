package com.gvitolo.hmi.machine;

import java.time.Instant;

public record MachineConnectionStatus(
        String machineId,
        boolean connected,
        boolean simulated,
        Instant lastSuccessfulPollAt,
        Instant lastFailedPollAt,
        String lastError,
        int consecutiveFailures,
        Instant nextRetryAt
) {
    public static MachineConnectionStatus disconnected(String machineId, boolean simulated) {
        return new MachineConnectionStatus(machineId, false, simulated, null, null, null, 0, null);
    }

    public MachineConnectionStatus success(Instant at, boolean simulated) {
        return new MachineConnectionStatus(machineId, true, simulated, at, lastFailedPollAt, null, 0, null);
    }

    public MachineConnectionStatus failure(Instant at, String error, int failures, Instant nextRetryAt) {
        return new MachineConnectionStatus(machineId, false, simulated, lastSuccessfulPollAt, at, error, failures, nextRetryAt);
    }
}
