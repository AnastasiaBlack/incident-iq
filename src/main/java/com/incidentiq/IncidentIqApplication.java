package com.incidentiq;

import com.incidentiq.agent.constraints.HarnessConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(HarnessConfig.class)
public class IncidentIqApplication {

	public static void main(String[] args) {
		SpringApplication.run(IncidentIqApplication.class, args);
	}

}
