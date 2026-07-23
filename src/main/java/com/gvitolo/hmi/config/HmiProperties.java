package com.gvitolo.hmi.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.ZoneId;
import java.util.List;

@Validated
@ConfigurationProperties(prefix = "hmi")
public record HmiProperties(
        @NotNull Duration pollInterval,
        @NotNull ZoneId zoneId,
        @Valid @NotNull ModbusProperties modbus,
        @NotEmpty List<@Valid MachineProperties> machines
) {
    public HmiProperties {
        machines = List.copyOf(machines);
    }

    public record ModbusProperties(
            @NotBlank String host,
            @NotNull Duration responseTimeout,
            @NotNull Duration reconnectDelay,
            @NotNull Duration maximumReconnectDelay
    ) {
        public ModbusProperties {
            if (maximumReconnectDelay.compareTo(reconnectDelay) < 0) {
                throw new IllegalArgumentException("maximumReconnectDelay must be >= reconnectDelay");
            }
        }
    }

    public record MachineProperties(
            @NotBlank String id,
            @Min(1) @Max(65535) int port,
            @Min(1) @Max(247) int unitId,
            @Min(0) int holdingRegisterAddress,
            @Min(2) int holdingRegisterCount,
            @Min(0) int coilAddress,
            @Min(3) int coilCount,
            @Positive double valueScale
    ) {
    }
}
