package com.incidentiq.agent;

public record ToolResult(
        String callId,
        String toolName,
        String content
) {}