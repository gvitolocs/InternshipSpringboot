package com.gvitolo.hmi.api;

import com.gvitolo.hmi.machine.MachineDefinition;
import com.gvitolo.hmi.monitoring.MachineMonitoringService;
import com.gvitolo.hmi.machine.MachineCatalog;
import com.gvitolo.hmi.persistence.MachineReadingMapper;
import com.gvitolo.hmi.persistence.MachineReadingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/machines")
public class MachineController {
    private static final int DEFAULT_PAGE_SIZE = 50;
    private static final int MAX_PAGE_SIZE = 200;

    private final MachineCatalog catalog;
    private final MachineMonitoringService monitoringService;
    private final MachineReadingRepository repository;
    private final MachineReadingMapper mapper;
    private final Clock clock;

    public MachineController(
            MachineCatalog catalog,
            MachineMonitoringService monitoringService,
            MachineReadingRepository repository,
            MachineReadingMapper mapper,
            Clock clock
    ) {
        this.catalog = catalog;
        this.monitoringService = monitoringService;
        this.repository = repository;
        this.mapper = mapper;
        this.clock = clock;
    }

    @GetMapping
    public List<MachineSummaryResponse> listMachines() {
        return catalog.findAll().stream()
                .map(this::summary)
                .toList();
    }

    @GetMapping("/{machineId}")
    public MachineSummaryResponse getMachine(@PathVariable String machineId) {
        return summary(catalog.require(machineId));
    }

    @GetMapping("/{machineId}/latest")
    public ResponseEntity<MachineReadingResponse> latestReading(@PathVariable String machineId) {
        MachineDefinition machine = catalog.require(machineId);
        return ResponseEntity.of(repository.findTopByMachineIdOrderByRecordedAtDescIdDesc(machine.id())
                .map(mapper::toDomain)
                .map(MachineReadingResponse::from));
    }

    @GetMapping("/{machineId}/readings")
    public PageResponse<MachineReadingResponse> readings(
            @PathVariable String machineId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        MachineDefinition machine = catalog.require(machineId);
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), normalizeSize(size));
        Page<MachineReadingResponse> readings;
        if (from == null && to == null) {
            readings = repository.findByMachineIdOrderByRecordedAtDescIdDesc(machine.id(), pageRequest)
                    .map(mapper::toDomain)
                    .map(MachineReadingResponse::from);
        } else {
            Instant lower = from == null ? Instant.EPOCH : from;
            Instant upper = to == null ? clock.instant() : to;
            if (lower.isAfter(upper)) {
                throw new IllegalArgumentException("from must be before or equal to to");
            }
            readings = repository.findByMachineIdAndRecordedAtBetweenOrderByRecordedAtDescIdDesc(
                            machine.id(),
                            lower,
                            upper,
                            pageRequest
                    )
                    .map(mapper::toDomain)
                    .map(MachineReadingResponse::from);
        }
        return PageResponse.from(readings);
    }

    private MachineSummaryResponse summary(MachineDefinition machine) {
        return MachineSummaryResponse.from(
                machine,
                monitoringService.status(machine),
                repository.findTopByMachineIdOrderByRecordedAtDescIdDesc(machine.id())
                        .map(mapper::toDomain)
                        .orElse(null)
        );
    }

    private int normalizeSize(int requestedSize) {
        if (requestedSize <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(requestedSize, MAX_PAGE_SIZE);
    }
}
