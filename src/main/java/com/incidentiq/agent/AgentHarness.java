package com.incidentiq.agent;

import com.incidentiq.agent.constraints.HarnessConfig;
import com.incidentiq.agent.decision.AgentDecisionProvider;
import com.incidentiq.enums.DecisionType;
import com.incidentiq.enums.InvestigationStatus;
import com.incidentiq.enums.Tool;
import com.incidentiq.model.IncidentRequest;
import com.incidentiq.model.InvestigationResult;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.UUID;

import static com.incidentiq.enums.InvestigationStatus.COMPLETE_ERROR;
import static com.incidentiq.enums.InvestigationStatus.COMPLETE_NO_PROGRESS;

@Component
public class AgentHarness {

    private final AgentDecisionProvider decisionProvider;
    private final ToolDispatcher dispatcher;
    private final HarnessConfig config;

    public AgentHarness(
            AgentDecisionProvider decisionProvider,
            ToolDispatcher dispatcher,
            HarnessConfig config
    ) {
        this.decisionProvider = decisionProvider;
        this.dispatcher = dispatcher;
        this.config = config;
    }

    public InvestigationResult run(IncidentRequest request) {

        var state = new InvestigationState(request);
        var calls = new EnumMap<Tool, Integer>(Tool.class);
        long start = System.nanoTime();
        long timeout = config.timeout().toNanos();

        for (int step = 0; step < config.maxSteps(); step++) {
            if (System.nanoTime() - start >= timeout) {
                return stopped(state, COMPLETE_NO_PROGRESS, "Investigation timed out");
            }
            var decision = decisionProvider.decide(state);
            if (System.nanoTime() - start >= timeout) {
                return stopped(state, COMPLETE_NO_PROGRESS, "Investigation timed out");
            }
            if (decision.type() == DecisionType.FINISH) {
                return decision.finalResult();
            }

            var tool = decision.toolName();
            if (!config.allowedTools().contains(tool)) {
                return stopped(state, COMPLETE_ERROR, "Tool is not allowed: " + tool);
            }
            if (calls.getOrDefault(tool, 0) >= config.maxCallsPerTool()) {
                return stopped(state, COMPLETE_NO_PROGRESS, "Call limit reached for " + tool);
            }

            var result = dispatcher.execute(tool, decision.arguments());
            calls.merge(tool, 1, Integer::sum);
            state.addResult(new ToolResult(UUID.randomUUID(), tool, decision.arguments(), result));
        }
        return stopped(state, COMPLETE_NO_PROGRESS, "Step limit reached");
    }

    private InvestigationResult stopped(InvestigationState state, InvestigationStatus status, String reason) {
        return new InvestigationResult(state.getRequest().service(), status, "", state.evidence(), reason);
    }
}
