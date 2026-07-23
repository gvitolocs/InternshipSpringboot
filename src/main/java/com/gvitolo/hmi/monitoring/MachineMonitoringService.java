package com.gvitolo.hmi.monitoring;

import com.gvitolo.hmi.config.HmiProperties;
import com.gvitolo.hmi.machine.MachineConnectionStatus;
import com.gvitolo.hmi.machine.MachineDefinition;
import com.gvitolo.hmi.machine.MachineReading;
import com.gvitolo.hmi.machine.MachineSensorValues;
import com.gvitolo.hmi.modbus.ModbusClient;
import com.gvitolo.hmi.persistence.MachineReadingMapper;
import com.gvitolo.hmi.persistence.MachineReadingRepository;
import com.gvitolo.hmi.realtime.MachineUpdatePublisher;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MachineMonitoringService {
    private static final Logger log = LoggerFactory.getLogger(MachineMonitoringService.class);

    private final ModbusClient modbusClient;
    private final MachineReadingRepository repository;
    private final MachineReadingMapper mapper;
    private final CounterService counterService;
    private final MachineUpdatePublisher publisher;
    private final Clock clock;
    private final BackoffPolicy backoffPolicy;
    private final MeterRegistry meterRegistry;
    private final Map<String, MachineConnectionStatus> statuses = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> latestPublishedEpochMillis = new ConcurrentHashMap<>();

    public MachineMonitoringService(
            ModbusClient modbusClient,
            MachineReadingRepository repository,
            MachineReadingMapper mapper,
            CounterService counterService,
            MachineUpdatePublisher publisher,
            HmiProperties properties,
            Clock clock,
            MeterRegistry meterRegistry
    ) {
        this.modbusClient = modbusClient;
        this.repository = repository;
        this.mapper = mapper;
        this.counterService = counterService;
        this.publisher = publisher;
        this.clock = clock;
        this.backoffPolicy = new BackoffPolicy(
                properties.modbus().reconnectDelay(),
                properties.modbus().maximumReconnectDelay()
        );
        this.meterRegistry = meterRegistry;
    }

    public void poll(MachineDefinition machine) {
        MachineConnectionStatus current = status(machine);
        Instant now = clock.instant();
        if (current.nextRetryAt() != null && now.isBefore(current.nextRetryAt())) {
            return;
        }

        Timer.Sample timer = Timer.start(meterRegistry);
        try {
            MachineSensorValues values = modbusClient.read(machine);
            MachineReading reading = counterService.apply(machine.id(), values, now);
            repository.save(mapper.toEntity(reading));
            statuses.put(machine.id(), current.success(now, values.simulated()));
            long readingEpochMillis = reading.recordedAt().toEpochMilli();
            long newestEpochMillis = latestPublishedEpochMillis.computeIfAbsent(machine.id(), ignored -> new AtomicLong())
                    .updateAndGet(previous -> Math.max(previous, readingEpochMillis));
            if (newestEpochMillis == readingEpochMillis) {
                publisher.publish(reading, status(machine));
            }
            meterRegistry.counter("hmi.poll.success", "machine", machine.id()).increment();
            meterRegistry.counter("hmi.readings.persisted", "machine", machine.id()).increment();
        } catch (Exception e) {
            int failures = current.consecutiveFailures() + 1;
            Instant nextRetryAt = now.plus(backoffPolicy.delayForFailures(failures));
            statuses.put(machine.id(), current.failure(now, conciseError(e), failures, nextRetryAt));
            meterRegistry.counter("hmi.poll.failure", "machine", machine.id()).increment();
            meterRegistry.counter("hmi.modbus.reconnect.scheduled", "machine", machine.id()).increment();
            log.warn("Polling failed for {}; retry after {}", machine.id(), nextRetryAt, e);
        } finally {
            timer.stop(meterRegistry.timer("hmi.poll.duration", "machine", machine.id()));
        }
    }

    public MachineConnectionStatus status(MachineDefinition machine) {
        return statuses.computeIfAbsent(machine.id(), ignored -> MachineConnectionStatus.disconnected(machine.id(), false));
    }

    public Optional<MachineConnectionStatus> findStatus(String machineId) {
        return Optional.ofNullable(statuses.get(machineId));
    }

    public void seedCounterFromLatest(MachineDefinition machine) {
        repository.findTopByMachineIdOrderByRecordedAtDescIdDesc(machine.id())
                .map(mapper::toDomain)
                .ifPresent(counterService::seed);
    }

    private String conciseError(Exception e) {
        String message = e.getMessage();
        return message == null || message.isBlank() ? e.getClass().getSimpleName() : message;
    }
}
