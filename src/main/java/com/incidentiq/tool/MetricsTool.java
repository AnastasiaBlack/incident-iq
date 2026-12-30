package com.incidentiq.tool;

import com.incidentiq.model.MetricsDto;
import org.springframework.stereotype.Component;

@Component
public class MetricsTool {

    public MetricsDto getMetrics(ToolArguments arguments) {
        return new MetricsDto(2400, 24, 100);
    }
}
