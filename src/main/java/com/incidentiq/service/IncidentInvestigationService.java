package com.incidentiq.service;

import com.incidentiq.LogLevel;
import com.incidentiq.model.IncidentRequest;
import com.incidentiq.model.InvestigationResult;
import com.incidentiq.tool.DeploymentTool;
import com.incidentiq.tool.LogsTool;
import com.incidentiq.tool.MetricsTool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IncidentInvestigationService {
    @Autowired
    public LogsTool logsTool;
    @Autowired
    public MetricsTool metricsTool;
    @Autowired
    public DeploymentTool deploymentTool;

    public InvestigationResult investigateIncident(IncidentRequest incidentRequest) {
        var metrics = metricsTool.getMetrics();
        var logs = logsTool.getLogs();
        var deployments = deploymentTool.getDeployment();

        List<String> evidence = new ArrayList<>();
        StringBuilder rootCause = new StringBuilder();
        String recommendation = "";

        if (logs.stream().anyMatch(log -> log.logLevel().equals(LogLevel.ERROR))) {
            evidence.add(logs.stream().filter(log -> log.logLevel().equals(LogLevel.ERROR)).findFirst().get().logMessage());
        }
        if(metrics.cpuUsagePercent()>80||metrics.connectionPoolUsagePercent()>80||metrics.p95LatencyMs()>2000) {
            evidence.add(String.valueOf(metrics.cpuUsagePercent()));
            evidence.add(String.valueOf(metrics.connectionPoolUsagePercent()));
            evidence.add(String.valueOf(metrics.p95LatencyMs()));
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

        return new InvestigationResult(incidentRequest.service(), "COMPLETED", rootCause.toString(), evidence, recommendation);
    }
}
