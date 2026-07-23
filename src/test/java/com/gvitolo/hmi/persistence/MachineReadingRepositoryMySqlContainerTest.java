package com.gvitolo.hmi.persistence;

import com.gvitolo.hmi.IndustrialHmiApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("simulated")
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(classes = IndustrialHmiApplication.class, properties = {
        "hmi.poll-interval=1h",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class MachineReadingRepositoryMySqlContainerTest {
    @Container
    private static final MySQLContainer<?> MYSQL = new MySQLContainer<>(DockerImageName.parse("mysql:8.4"));

    @Autowired
    private MachineReadingRepository repository;

    @DynamicPropertySource
    static void mysqlProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @Test
    void flywayMigrationSupportsJpaPersistenceOnMySql() {
        repository.deleteAll();
        repository.save(new MachineReadingEntity(
                "CS879",
                true,
                false,
                false,
                1,
                1,
                3.1,
                60.5,
                Instant.parse("2026-07-23T10:00:00Z")
        ));

        assertThat(repository.findTopByMachineIdOrderByRecordedAtDescIdDesc("CS879"))
                .hasValueSatisfying(reading -> assertThat(reading.getTemperature()).isEqualTo(60.5));
    }
}
