package com.gvitolo.hmi.machine;

import com.gvitolo.hmi.config.HmiProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class MachineCatalog {
    private final Map<String, MachineDefinition> machines;

    public MachineCatalog(HmiProperties properties) {
        Map<String, MachineDefinition> configured = new LinkedHashMap<>();
        for (HmiProperties.MachineProperties machine : properties.machines()) {
            MachineDefinition definition = new MachineDefinition(
                    normalize(machine.id()),
                    machine.port(),
                    machine.unitId(),
                    machine.holdingRegisterAddress(),
                    machine.holdingRegisterCount(),
                    machine.coilAddress(),
                    machine.coilCount(),
                    machine.valueScale()
            );
            if (configured.put(definition.id(), definition) != null) {
                throw new IllegalArgumentException("Duplicate machine id: " + definition.id());
            }
        }
        this.machines = Map.copyOf(configured);
    }

    public List<MachineDefinition> findAll() {
        return machines.values().stream()
                .sorted((left, right) -> left.id().compareTo(right.id()))
                .toList();
    }

    public MachineDefinition require(String machineId) {
        MachineDefinition machine = machines.get(normalize(machineId));
        if (machine == null) {
            throw new MachineNotFoundException(machineId);
        }
        return machine;
    }

    public boolean exists(String machineId) {
        return machines.containsKey(normalize(machineId));
    }

    private String normalize(String machineId) {
        return machineId == null ? "" : machineId.trim().toUpperCase(Locale.ROOT);
    }
}
