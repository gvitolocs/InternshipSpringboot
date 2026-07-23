package com.gvitolo.hmi;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("simulated")
@SpringBootTest(classes = IndustrialHmiApplication.class, properties = {
		"spring.datasource.url=jdbc:h2:mem:context;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"hmi.poll-interval=250ms"
})
class IndustrialHmiApplicationTests {

	@Test
	void contextLoads() {
	}

}
