package com.incidentiq.agent;

import org.springframework.stereotype.Component;

import java.util.List;

public class FakeDecisionProvider implements DecisionProvider {

    @Override
    public Decision next(
            String incident,
            List<ToolResult> evidence) {

        return switch (evidence.size()) {
            case 0 -> new Decision.CallTool("metrics");
            case 1 -> new Decision.CallTool("logs");
            case 2 -> new Decision.CallTool("deployments");
            default -> new Decision.Finish(
                    "Likely connection pool exhaustion"
            );
        };
    }
}
