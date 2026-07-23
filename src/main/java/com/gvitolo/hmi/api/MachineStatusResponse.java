package com.gvitolo.hmi.api;

import com.gvitolo.hmi.machine.MachineConnectionStatus;

import java.time.Instant;

public record MachineStatusResponse(
        String machineId,
        boolean connected,
        boolean simulated,
        Instant lastSuccessfulPollAt,
        Instant lastFailedPollAt,
        String lastError,
        int consecutiveFailures,
        Instant nextRetryAt
) {
    public static MachineStatusResponse from(MachineConnectionStatus status) {
        return new MachineStatusResponse(
                status.machineId(),
                status.connected(),
                status.simulated(),
                status.lastSuccessfulPollAt(),
                status.lastFailedPollAt(),
                status.lastError(),
                status.consecutiveFailures(),
                status.nextRetryAt()
        );
    }
}
