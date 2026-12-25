package com.incidentiq.model;

public record MetricsDto(
        long p95LatencyMs,
        double cpuUsagePercent,
        double connectionPoolUsagePercent
) {}
