package com.incidentiq.agent.constraints;

import com.incidentiq.enums.Tool;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.Set;

@ConfigurationProperties(prefix = "agent.harness")
public record HarnessConfig(
        int maxSteps,
        int maxCallsPerTool,
        Duration timeout,
        Set<Tool> allowedTools
) {}
