package com.incidentiq.agent;

import java.util.List;

public record AgentRun(
        String status,
        String diagnosis,
        List<ToolResult> evidence
) {}
