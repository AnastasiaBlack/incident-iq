package com.incidentiq.agent.decision;

import com.incidentiq.agent.InvestigationState;
import com.incidentiq.enums.DecisionType;
import com.incidentiq.enums.InvestigationStatus;
import com.incidentiq.enums.Tool;
import com.incidentiq.model.InvestigationResult;
import com.incidentiq.tool.ToolArguments;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class FakeDecisionProvider implements AgentDecisionProvider {
    private static final List<Tool> STEPS = List.of(Tool.METRICS_TOOL, Tool.LOGS_TOOL, Tool.DEPLOYMENTS_TOOL);

    @Override
    public AgentDecision decide(InvestigationState state) {
        var service = state.getRequest().service();
        for (var tool : STEPS) {
            if (!state.hasResult(tool)) {
                var now = Instant.now();
                return new AgentDecision(DecisionType.CALL_TOOL, tool,
                        new ToolArguments(service, now.minusSeconds(3000), now), new InvestigationResult());
            }
        }
        return new AgentDecision(DecisionType.FINISH, null, null,
                new InvestigationResult(service, InvestigationStatus.COMPLETE_ROOTCAUSE_FOUND,
                        "Likely connection pool exhaustion", state.evidence(),
                        "Verify connection pool configuration and compare the pool size with the previous deployment."));
    }
}
