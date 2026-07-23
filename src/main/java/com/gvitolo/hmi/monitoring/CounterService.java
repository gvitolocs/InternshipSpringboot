package com.gvitolo.hmi.monitoring;

import com.gvitolo.hmi.config.HmiProperties;
import com.gvitolo.hmi.machine.MachineReading;
import com.gvitolo.hmi.machine.MachineSensorValues;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CounterService {
    private final HmiProperties properties;
    private final Map<String, CounterState> counters = new ConcurrentHashMap<>();

    public CounterService(HmiProperties properties) {
        this.properties = properties;
    }

    public MachineReading apply(String machineId, MachineSensorValues values, Instant timestamp) {
        CounterState state = counters.computeIfAbsent(machineId, ignored -> new CounterState());
        return state.apply(machineId, values, timestamp, properties);
    }

    public void seed(MachineReading latest) {
        counters.put(latest.machineId(), new CounterState(
                latest.totalCounter(),
                latest.dailyCounter(),
                LocalDate.ofInstant(latest.recordedAt(), properties.zoneId())
        ));
    }

    static final class CounterState {
        private long totalCounter;
        private long dailyCounter;
        private LocalDate dailyCounterDate;

        CounterState() {
        }

        CounterState(long totalCounter, long dailyCounter, LocalDate dailyCounterDate) {
            this.totalCounter = totalCounter;
            this.dailyCounter = dailyCounter;
            this.dailyCounterDate = dailyCounterDate;
        }

        synchronized MachineReading apply(
                String machineId,
                MachineSensorValues values,
                Instant timestamp,
                HmiProperties properties
        ) {
            LocalDate readingDate = LocalDate.ofInstant(timestamp, properties.zoneId());
            if (dailyCounterDate == null || !dailyCounterDate.equals(readingDate)) {
                dailyCounter = 0;
                dailyCounterDate = readingDate;
            }
            if (values.running()) {
                totalCounter++;
                dailyCounter++;
            }
            return new MachineReading(
                    machineId,
                    values.running(),
                    values.alarm1(),
                    values.alarm2(),
                    totalCounter,
                    dailyCounter,
                    values.velocity(),
                    values.temperature(),
                    timestamp
            );
        }
    }
}
