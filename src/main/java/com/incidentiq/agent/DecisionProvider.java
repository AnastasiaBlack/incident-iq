package com.incidentiq.agent;

import java.util.List;

public interface DecisionProvider {
    Decision next(
            String incident,
            List<ToolResult> evidence
    );
}
