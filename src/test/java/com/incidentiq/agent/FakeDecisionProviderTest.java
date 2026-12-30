package com.incidentiq.agent;

import com.incidentiq.agent.decision.FakeDecisionProvider;
import com.incidentiq.enums.DecisionType;
import com.incidentiq.model.IncidentRequest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static com.incidentiq.enums.Tool.*;
import static org.assertj.core.api.Assertions.assertThat;

class FakeDecisionProviderTest {
    @Test
    void requestsEachToolInOrderAndFinishesWithItsEvidence() {
        var provider = new FakeDecisionProvider();
        var state = new InvestigationState(new IncidentRequest("billing", "Timeouts"));
        for (var tool : List.of(METRICS_TOOL, LOGS_TOOL, DEPLOYMENTS_TOOL)) {
            var decision = provider.decide(state);
            assertThat(decision.type()).isEqualTo(DecisionType.CALL_TOOL);
            assertThat(decision.toolName()).isEqualTo(tool);
            assertThat(decision.arguments().service()).isEqualTo("billing");
            assertThat(decision.arguments().from()).isBefore(decision.arguments().to());
            state.addResult(new ToolResult(UUID.randomUUID(), tool, decision.arguments(), tool.name()));
        }
        var finish = provider.decide(state);
        assertThat(finish.type()).isEqualTo(DecisionType.FINISH);
        assertThat(finish.finalResult().evidence()).containsExactly("METRICS_TOOL", "LOGS_TOOL", "DEPLOYMENTS_TOOL");
    }
}
