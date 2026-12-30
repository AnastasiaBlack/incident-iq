package com.incidentiq.agent;

import com.incidentiq.enums.Tool;
import com.incidentiq.tool.DeploymentTool;
import com.incidentiq.tool.LogsTool;
import com.incidentiq.tool.MetricsTool;
import com.incidentiq.tool.ToolArguments;
import org.springframework.stereotype.Component;

@Component
public class ToolDispatcher {
    private final MetricsTool metricsTool;
    private final DeploymentTool deploymentTool;
    private final LogsTool logsTool;

    public ToolDispatcher(MetricsTool metricsTool, DeploymentTool deploymentTool, LogsTool logsTool) {
        this.metricsTool = metricsTool;
        this.deploymentTool = deploymentTool;
        this.logsTool = logsTool;
    }

    public Object execute(
            Tool toolName,
            ToolArguments arguments) {

        return switch (toolName) {
            case METRICS_TOOL -> metricsTool.getMetrics(arguments);

            case LOGS_TOOL -> logsTool.getLogs(arguments);

            case DEPLOYMENTS_TOOL -> deploymentTool.getDeployments(arguments);
        };
    }
}