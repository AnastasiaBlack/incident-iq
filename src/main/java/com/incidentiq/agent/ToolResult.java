package com.incidentiq.agent;

import com.incidentiq.enums.Tool;
import com.incidentiq.tool.ToolArguments;

import java.util.UUID;

public record ToolResult(
        UUID callId,
        Tool toolName,
        ToolArguments arguments,
        Object result
) {}