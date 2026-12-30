package com.incidentiq.tool;

import com.incidentiq.model.MetricsDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MetricsTool {

    public List<MetricsDto> getMetrics(ToolArguments arguments) {
        ArrayList<MetricsDto> metrics = new ArrayList<>();
        metrics.add(new MetricsDto(2400, 24, 100));
        return metrics;
    }
}
