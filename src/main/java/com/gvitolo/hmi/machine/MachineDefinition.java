package com.gvitolo.hmi.machine;

public record MachineDefinition(
        String id,
        int port,
        int unitId,
        int holdingRegisterAddress,
        int holdingRegisterCount,
        int coilAddress,
        int coilCount,
        double valueScale
) {
    public MachineDefinition {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Machine id must not be blank");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid port for " + id + ": " + port);
        }
        if (unitId < 1 || unitId > 247) {
            throw new IllegalArgumentException("Invalid unit id for " + id + ": " + unitId);
        }
        if (holdingRegisterCount < 2) {
            throw new IllegalArgumentException("At least two holding registers are required for " + id);
        }
        if (coilCount < 3) {
            throw new IllegalArgumentException("At least three coils are required for " + id);
        }
        if (valueScale <= 0) {
            throw new IllegalArgumentException("valueScale must be positive for " + id);
        }
    }
}
