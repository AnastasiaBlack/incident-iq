package com.incidentiq.tool;

import com.incidentiq.model.MetricsDto;
import org.springframework.stereotype.Component;

@Component
public class MetricsTool {

    public MetricsDto getMetrics() {
        return new MetricsDto(2400, 24, 100);
    }
}
