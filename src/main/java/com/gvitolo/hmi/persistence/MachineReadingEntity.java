package com.gvitolo.hmi.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "machine_readings")
public class MachineReadingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "machine_id", nullable = false, length = 16)
    private String machineId;

    @Column(nullable = false)
    private boolean running;

    @Column(name = "alarm_1", nullable = false)
    private boolean alarm1;

    @Column(name = "alarm_2", nullable = false)
    private boolean alarm2;

    @Column(name = "total_counter", nullable = false)
    private long totalCounter;

    @Column(name = "daily_counter", nullable = false)
    private long dailyCounter;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal velocity;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal temperature;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    protected MachineReadingEntity() {
    }

    public MachineReadingEntity(
            String machineId,
            boolean running,
            boolean alarm1,
            boolean alarm2,
            long totalCounter,
            long dailyCounter,
            double velocity,
            double temperature,
            Instant recordedAt
    ) {
        this.machineId = machineId;
        this.running = running;
        this.alarm1 = alarm1;
        this.alarm2 = alarm2;
        this.totalCounter = totalCounter;
        this.dailyCounter = dailyCounter;
        this.velocity = BigDecimal.valueOf(velocity);
        this.temperature = BigDecimal.valueOf(temperature);
        this.recordedAt = recordedAt;
    }

    public Long getId() {
        return id;
    }

    public String getMachineId() {
        return machineId;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isAlarm1() {
        return alarm1;
    }

    public boolean isAlarm2() {
        return alarm2;
    }

    public long getTotalCounter() {
        return totalCounter;
    }

    public long getDailyCounter() {
        return dailyCounter;
    }

    public double getVelocity() {
        return velocity.doubleValue();
    }

    public double getTemperature() {
        return temperature.doubleValue();
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
