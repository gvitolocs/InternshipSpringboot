package com.gvitolo.hmi.persistence;

import com.gvitolo.hmi.IndustrialHmiApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ContextConfiguration;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:repository;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true"
})
@ContextConfiguration(classes = IndustrialHmiApplication.class)
class MachineReadingRepositoryTest {
    @Autowired
    private MachineReadingRepository repository;

    @Test
    void findsLatestAndRangeForOneMachine() {
        Instant base = Instant.parse("2026-07-23T10:00:00Z");
        repository.save(new MachineReadingEntity("CS879", true, false, false, 1, 1, 3.1, 60.1, base));
        repository.save(new MachineReadingEntity("CS879", true, true, false, 2, 2, 3.2, 61.2, base.plusSeconds(10)));
        repository.save(new MachineReadingEntity("CS880", true, false, false, 1, 1, 2.9, 59.4, base.plusSeconds(20)));

        assertThat(repository.findTopByMachineIdOrderByRecordedAtDescIdDesc("CS879"))
                .hasValueSatisfying(reading -> {
                    assertThat(reading.getMachineId()).isEqualTo("CS879");
                    assertThat(reading.getTotalCounter()).isEqualTo(2);
                    assertThat(reading.isAlarm1()).isTrue();
                });

        Page<MachineReadingEntity> page = repository.findByMachineIdAndRecordedAtBetweenOrderByRecordedAtDescIdDesc(
                "CS879",
                base.minusSeconds(1),
                base.plusSeconds(11),
                PageRequest.of(0, 10)
        );

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent())
                .extracting(MachineReadingEntity::getTotalCounter)
                .containsExactly(2L, 1L);
    }
}
