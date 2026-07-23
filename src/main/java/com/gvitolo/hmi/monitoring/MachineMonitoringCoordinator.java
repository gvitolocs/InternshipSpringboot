package com.gvitolo.hmi.monitoring;

import com.gvitolo.hmi.config.HmiProperties;
import com.gvitolo.hmi.machine.MachineCatalog;
import com.gvitolo.hmi.machine.MachineDefinition;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Component
public class MachineMonitoringCoordinator {
    private static final Logger log = LoggerFactory.getLogger(MachineMonitoringCoordinator.class);

    private final MachineCatalog catalog;
    private final MachineMonitoringService monitoringService;
    private final HmiProperties properties;
    private final ScheduledThreadPoolExecutor executor;
    private final List<ScheduledFuture<?>> futures = new ArrayList<>();

    public MachineMonitoringCoordinator(
            MachineCatalog catalog,
            MachineMonitoringService monitoringService,
            HmiProperties properties,
            ScheduledThreadPoolExecutor machinePollingExecutor
    ) {
        this.catalog = catalog;
        this.monitoringService = monitoringService;
        this.properties = properties;
        this.executor = machinePollingExecutor;
    }

    @EventListener(ApplicationReadyEvent.class)
    public synchronized void start() {
        if (!futures.isEmpty()) {
            return;
        }
        for (MachineDefinition machine : catalog.findAll()) {
            monitoringService.seedCounterFromLatest(machine);
            ScheduledFuture<?> future = executor.scheduleWithFixedDelay(
                    () -> monitoringService.poll(machine),
                    0,
                    properties.pollInterval().toMillis(),
                    TimeUnit.MILLISECONDS
            );
            futures.add(future);
            log.info("Started monitoring {} on Modbus TCP port {}", machine.id(), machine.port());
        }
    }

    @PreDestroy
    public synchronized void stop() {
        futures.forEach(future -> future.cancel(true));
        futures.clear();
        executor.shutdownNow();
        log.info("Machine monitoring stopped");
    }
}
