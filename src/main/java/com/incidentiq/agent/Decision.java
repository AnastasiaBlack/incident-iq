package com.incidentiq.agent;

public sealed interface Decision {

    record CallTool(String toolName)
            implements Decision {}

    record Finish(String diagnosis)
            implements Decision {}
}