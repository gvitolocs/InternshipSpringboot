package com.gvitolo.hmi.api;

import com.gvitolo.hmi.machine.MachineDefinition;

public record MachineDefinitionResponse(
        String id,
        int port,
        int unitId,
        int holdingRegisterAddress,
        int holdingRegisterCount,
        int coilAddress,
        int coilCount,
        double valueScale
) {
    public static MachineDefinitionResponse from(MachineDefinition definition) {
        return new MachineDefinitionResponse(
                definition.id(),
                definition.port(),
                definition.unitId(),
                definition.holdingRegisterAddress(),
                definition.holdingRegisterCount(),
                definition.coilAddress(),
                definition.coilCount(),
                definition.valueScale()
        );
    }
}
