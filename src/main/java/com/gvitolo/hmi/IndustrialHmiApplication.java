package com.gvitolo.hmi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class IndustrialHmiApplication {

	public static void main(String[] args) {
		SpringApplication.run(IndustrialHmiApplication.class, args);
	}

}
