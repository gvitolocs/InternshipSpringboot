package com.gvitolo.hmi.machine;

public class MachineNotFoundException extends RuntimeException {
    public MachineNotFoundException(String machineId) {
        super("Unknown machine: " + machineId);
    }
}
