package com.gvitolo.hmi.api;

import com.gvitolo.hmi.persistence.MachineReadingRepository;
import com.gvitolo.hmi.IndustrialHmiApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("simulated")
@AutoConfigureMockMvc
@SpringBootTest(classes = IndustrialHmiApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:api;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "hmi.poll-interval=100ms"
})
class MachineControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MachineReadingRepository repository;

    @Test
    void exposesDashboardRestAndHealth() throws Exception {
        awaitReadings();

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Industrial HMI")));

        mockMvc.perform(get("/api/machines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].machine.id").value("CS879"))
                .andExpect(jsonPath("$[0].latestReading.machineId").value("CS879"))
                .andExpect(jsonPath("$[0].status.connected").value(true));

        mockMvc.perform(get("/api/machines/CS879/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.machineId").value("CS879"));

        mockMvc.perform(get("/api/machines/CS879/readings").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.size").value(2));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void rejectsUnknownMachinesAndInvalidRanges() throws Exception {
        mockMvc.perform(get("/api/machines/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Machine not found"));

        mockMvc.perform(get("/api/machines/CS879/readings")
                        .param("from", "2026-07-24T00:00:00Z")
                        .param("to", "2026-07-23T00:00:00Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request"));
    }

    private void awaitReadings() throws InterruptedException {
        Instant deadline = Instant.now().plusSeconds(5);
        while (repository.count() < 6 && Instant.now().isBefore(deadline)) {
            Thread.sleep(100);
        }
        assertThat(repository.count()).isGreaterThanOrEqualTo(6);
    }
}
