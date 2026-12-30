package com.incidentiq.tool;

import com.incidentiq.model.DeploymentDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeploymentTool {
    public List<DeploymentDto> getDeployments(ToolArguments arguments) {
        return List.of(
                new DeploymentDto("1.1", 30),
                new DeploymentDto("2.1", 5)
        );
    }
}
