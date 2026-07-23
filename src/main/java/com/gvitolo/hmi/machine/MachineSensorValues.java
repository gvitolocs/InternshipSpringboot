package com.gvitolo.hmi.machine;

public record MachineSensorValues(
        boolean running,
        boolean alarm1,
        boolean alarm2,
        double velocity,
        double temperature,
        boolean simulated
) {
}
