package com.gvitolo.hmi.modbus;

import com.gvitolo.hmi.machine.MachineDefinition;
import com.gvitolo.hmi.machine.MachineSensorValues;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
@Profile("simulated")
public class SimulatedModbusClient implements ModbusClient {
    private final Map<String, AtomicLong> ticks = new ConcurrentHashMap<>();

    @Override
    public MachineSensorValues read(MachineDefinition machine) {
        long tick = ticks.computeIfAbsent(machine.id(), ignored -> new AtomicLong()).incrementAndGet();
        int offset = switch (machine.id()) {
            case "CS879" -> 0;
            case "CS880" -> 11;
            case "CS881" -> 23;
            default -> 5;
        };
        boolean running = (tick + offset) % 9 != 0;
        boolean alarm1 = (tick + offset) % 29 == 0;
        boolean alarm2 = (tick + offset) % 41 == 0;
        double velocity = running ? 2.5 + ((tick + offset) % 25) / 10.0 : 0.0;
        double temperature = 58.0 + ((tick + offset) % 18) * 0.7 + (alarm1 || alarm2 ? 7.0 : 0.0);
        return new MachineSensorValues(running, alarm1, alarm2, velocity, temperature, true);
    }
}
