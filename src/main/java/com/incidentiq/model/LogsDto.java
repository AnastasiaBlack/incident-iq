package com.incidentiq.model;

import com.incidentiq.LogLevel;

public record LogsDto(
        String logMessage,
        LogLevel logLevel
) {
}
