package com.gvitolo.hmi.health;

import com.gvitolo.hmi.config.HmiProperties;
import com.gvitolo.hmi.machine.MachineCatalog;
import com.gvitolo.hmi.machine.MachineConnectionStatus;
import com.gvitolo.hmi.monitoring.MachineMonitoringService;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component("machines")
public class MachineHealthIndicator implements HealthIndicator {
    private final MachineCatalog catalog;
    private final MachineMonitoringService monitoringService;
    private final HmiProperties properties;
    private final Clock clock;

    public MachineHealthIndicator(
            MachineCatalog catalog,
            MachineMonitoringService monitoringService,
            HmiProperties properties,
            Clock clock
    ) {
        this.catalog = catalog;
        this.monitoringService = monitoringService;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public Health health() {
        Map<String, Object> machineDetails = new LinkedHashMap<>();
        boolean degraded = false;
        Instant staleBefore = clock.instant().minus(properties.pollInterval().multipliedBy(5));

        for (var machine : catalog.findAll()) {
            MachineConnectionStatus status = monitoringService.status(machine);
            boolean stale = status.lastSuccessfulPollAt() != null && status.lastSuccessfulPollAt().isBefore(staleBefore);
            degraded = degraded || status.consecutiveFailures() > 0 || stale;
            machineDetails.put(machine.id(), Map.of(
                    "connected", status.connected(),
                    "simulated", status.simulated(),
                    "lastSuccessfulPollAt", nullable(status.lastSuccessfulPollAt()),
                    "lastFailedPollAt", nullable(status.lastFailedPollAt()),
                    "lastError", nullable(status.lastError()),
                    "consecutiveFailures", status.consecutiveFailures(),
                    "nextRetryAt", nullable(status.nextRetryAt()),
                    "stale", stale
            ));
        }

        Health.Builder builder = degraded ? Health.down() : Health.up();
        return builder.withDetail("machines", machineDetails).build();
    }

    private Object nullable(Object value) {
        return value == null ? "none" : value;
    }
}
