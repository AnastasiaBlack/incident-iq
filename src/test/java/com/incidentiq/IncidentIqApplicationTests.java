package com.incidentiq;

import com.incidentiq.agent.constraints.HarnessConfig;
import com.incidentiq.enums.Tool;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentIqApplicationTests {

    @Test
    void investigatesThroughAgentEndpoint(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(post("/api/incidents/agentic/investigate")
                        .contentType("application/json")
                        .content("""
                                {"service":"billing","description":"Timeouts"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("billing"))
                .andExpect(jsonPath("$.status").value("COMPLETE_ROOTCAUSE_FOUND"))
                .andExpect(jsonPath("$.evidence.length()").value(3))
                .andExpect(jsonPath("$.suspectedRootCause").value("Likely connection pool exhaustion"));
    }

    @Test
    void bindsHarnessConfig(@Autowired HarnessConfig config) {
        assertThat(config.maxSteps()).isEqualTo(6);
        assertThat(config.maxCallsPerTool()).isEqualTo(2);
        assertThat(config.timeout()).isEqualTo(Duration.ofSeconds(30));
        assertThat(config.allowedTools()).containsExactlyInAnyOrder(
                Tool.METRICS_TOOL, Tool.LOGS_TOOL, Tool.DEPLOYMENTS_TOOL);
    }
}
