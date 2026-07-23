package com.gvitolo.hmi.monitoring;

import com.gvitolo.hmi.TestFixtures;
import com.gvitolo.hmi.machine.MachineReading;
import com.gvitolo.hmi.machine.MachineSensorValues;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CounterServiceTest {
    private final CounterService counterService = new CounterService(TestFixtures.properties());

    @Test
    void incrementsOnlyWhileRunningAndResetsDailyCounterAtDateBoundary() {
        MachineReading first = counterService.apply(
                "CS879",
                new MachineSensorValues(true, false, false, 1.0, 2.0, true),
                Instant.parse("2026-07-23T10:00:00Z")
        );
        MachineReading stopped = counterService.apply(
                "CS879",
                new MachineSensorValues(false, false, false, 0.0, 2.0, true),
                Instant.parse("2026-07-23T10:00:01Z")
        );
        MachineReading nextDay = counterService.apply(
                "CS879",
                new MachineSensorValues(true, false, false, 1.0, 2.0, true),
                Instant.parse("2026-07-24T00:00:01Z")
        );

        assertThat(first.totalCounter()).isEqualTo(1);
        assertThat(first.dailyCounter()).isEqualTo(1);
        assertThat(stopped.totalCounter()).isEqualTo(1);
        assertThat(stopped.dailyCounter()).isEqualTo(1);
        assertThat(nextDay.totalCounter()).isEqualTo(2);
        assertThat(nextDay.dailyCounter()).isEqualTo(1);
    }

    @Test
    void canSeedCountersFromLatestPersistedReading() {
        counterService.seed(TestFixtures.reading("CS880", Instant.parse("2026-07-23T08:00:00Z")));

        MachineReading reading = counterService.apply("CS880", TestFixtures.runningValues(), Instant.parse("2026-07-23T08:00:01Z"));

        assertThat(reading.totalCounter()).isEqualTo(10);
        assertThat(reading.dailyCounter()).isEqualTo(5);
    }
}
