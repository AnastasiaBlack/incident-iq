package com.incidentiq.tool;

import java.time.Instant;

public record ToolArguments(
        String service,
        Instant from,
        Instant to
) {}