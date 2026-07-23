package com.gvitolo.hmi.api;

import com.gvitolo.hmi.machine.MachineConnectionStatus;
import com.gvitolo.hmi.machine.MachineDefinition;
import com.gvitolo.hmi.machine.MachineReading;

public record MachineSummaryResponse(
        MachineDefinitionResponse machine,
        MachineStatusResponse status,
        MachineReadingResponse latestReading
) {
    public static MachineSummaryResponse from(
            MachineDefinition definition,
            MachineConnectionStatus status,
            MachineReading latestReading
    ) {
        return new MachineSummaryResponse(
                MachineDefinitionResponse.from(definition),
                MachineStatusResponse.from(status),
                latestReading == null ? null : MachineReadingResponse.from(latestReading)
        );
    }
}
