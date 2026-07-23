package com.gvitolo.hmi.machine;

import com.gvitolo.hmi.TestFixtures;
import com.gvitolo.hmi.config.HmiProperties;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MachineCatalogTest {
    @Test
    void listsMachinesInStableOrder() {
        MachineCatalog catalog = new MachineCatalog(TestFixtures.properties());

        assertThat(catalog.findAll())
                .extracting(MachineDefinition::id)
                .containsExactly("CS879", "CS880", "CS881");
    }

    @Test
    void normalizesMachineIdsOnLookup() {
        MachineCatalog catalog = new MachineCatalog(TestFixtures.properties());

        assertThat(catalog.require(" cs880 ").id()).isEqualTo("CS880");
    }

    @Test
    void rejectsDuplicateMachineIdsAfterNormalization() {
        HmiProperties properties = new HmiProperties(
                Duration.ofSeconds(1),
                ZoneId.of("UTC"),
                new HmiProperties.ModbusProperties(
                        "127.0.0.1",
                        Duration.ofSeconds(1),
                        Duration.ofSeconds(2),
                        Duration.ofSeconds(30)
                ),
                List.of(
                        TestFixtures.machineProperties("CS879", 1502),
                        TestFixtures.machineProperties(" cs879 ", 1503)
                )
        );

        assertThatThrownBy(() -> new MachineCatalog(properties))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate machine id");
    }
}
