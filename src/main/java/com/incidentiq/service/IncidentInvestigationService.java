package com.incidentiq.service;

import com.incidentiq.LogLevel;
import com.incidentiq.agent.AgentHarness;
import com.incidentiq.enums.InvestigationStatus;
import com.incidentiq.model.IncidentRequest;
import com.incidentiq.model.InvestigationResult;
import com.incidentiq.tool.DeploymentTool;
import com.incidentiq.tool.LogsTool;
import com.incidentiq.tool.MetricsTool;
import com.incidentiq.tool.ToolArguments;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IncidentInvestigationService {
    public LogsTool logsTool;
    public MetricsTool metricsTool;
    public DeploymentTool deploymentTool;
    public AgentHarness agentHarness;

    public IncidentInvestigationService(LogsTool logsTool, MetricsTool metricsTool, DeploymentTool deploymentTool, AgentHarness agentHarness) {
        this.logsTool = logsTool;
        this.metricsTool = metricsTool;
        this.deploymentTool = deploymentTool;
        this.agentHarness = agentHarness;
    }

    public InvestigationResult investigateIncident(IncidentRequest incidentRequest) {
        var arguments = new ToolArguments(incidentRequest.service(), null, null);
        var metrics = metricsTool.getMetrics(arguments);
        var logs = logsTool.getLogs(arguments);
        var deployments = deploymentTool.getDeployments(arguments);

        List<String> evidence = new ArrayList<>();
        StringBuilder rootCause = new StringBuilder();
        String recommendation = "";

        if (logs.stream().anyMatch(log -> log.logLevel().equals(LogLevel.ERROR))) {
            evidence.add(logs.stream().filter(log -> log.logLevel().equals(LogLevel.ERROR)).findFirst().get().logMessage());
        }
        for (var metric : metrics) {
            if (metric.cpuUsagePercent() <= 80 && metric.connectionPoolUsagePercent() <= 80
                    && metric.p95LatencyMs() <= 2000) {
                continue;
            }
            evidence.add("CPU usage: " + metric.cpuUsagePercent() + "%");
            evidence.add("Connection pool usage: "
                    + metric.connectionPoolUsagePercent() + "%");
            evidence.add("p95 latency: " + metric.p95LatencyMs() + " ms");
        }
        if (deployments.size() < 2) {
            return new InvestigationResult(incidentRequest.service(), InvestigationStatus.COMPLETE_NO_PROGRESS,
                    "", evidence, "Collect more deployment history");
        }
        var newDeployment = deployments.get(deployments.size()-1);
        var previousDeployment = deployments.get(deployments.size()-2);
        if (!newDeployment.version().equals(previousDeployment.version())) {
            rootCause.append(String.format("New version %s was deployed", newDeployment.version()));
            if(newDeployment.poolSize() < previousDeployment.poolSize()) {
                rootCause.append( ".").append(String.format("Pool size changed with deployment from %d to %d", previousDeployment.poolSize(), newDeployment.poolSize()));
                recommendation = "Verify connection pool configuration";
            }
        }

        var status = rootCause.isEmpty()
                ? InvestigationStatus.COMPLETE_NO_PROGRESS
                : InvestigationStatus.COMPLETE_ROOTCAUSE_FOUND;
        return new InvestigationResult(incidentRequest.service(), status, rootCause.toString(), evidence, recommendation);
    }

    public InvestigationResult investigateWithAgents (IncidentRequest request) {
        return agentHarness.run(request);
    }
}
