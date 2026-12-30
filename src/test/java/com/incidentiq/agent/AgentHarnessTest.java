package com.incidentiq.agent;

import com.incidentiq.agent.constraints.HarnessConfig;
import com.incidentiq.agent.decision.AgentDecision;
import com.incidentiq.enums.DecisionType;
import com.incidentiq.enums.Tool;
import com.incidentiq.model.IncidentRequest;
import com.incidentiq.tool.ToolArguments;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Set;

import static com.incidentiq.enums.InvestigationStatus.*;
import static com.incidentiq.enums.Tool.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AgentHarnessTest {
    private final ToolDispatcher dispatcher = mock(ToolDispatcher.class);
    private final IncidentRequest request = new IncidentRequest("billing", "Slow responses");
    private final ToolArguments arguments = new ToolArguments(request.service(), null, null);

    private AgentDecision call(Tool tool) {
        return new AgentDecision(DecisionType.CALL_TOOL, tool, arguments, null);
    }

    @Test
    void countsCallsIndependentlyAndKeepsEvidenceAtTheLimit() {
        var config = new HarnessConfig(6, 1, Duration.ofSeconds(30), Set.of(LOGS_TOOL, METRICS_TOOL));
        var harness = new AgentHarness(state -> call(state.getToolResults().size() == 1
                ? LOGS_TOOL : METRICS_TOOL), dispatcher, config);
        when(dispatcher.execute(METRICS_TOOL, arguments)).thenReturn("high latency");
        when(dispatcher.execute(LOGS_TOOL, arguments)).thenReturn("timeout");

        var result = harness.run(request);

        assertThat(result.status()).isEqualTo(COMPLETE_NO_PROGRESS);
        assertThat(result.evidence()).containsExactly("high latency", "timeout");
        verify(dispatcher).execute(METRICS_TOOL, arguments);
        verify(dispatcher).execute(LOGS_TOOL, arguments);
        verifyNoMoreInteractions(dispatcher);
    }

    @Test
    void blocksDisallowedToolsBeforeDispatch() {
        var config = new HarnessConfig(4, 2, Duration.ofSeconds(30), Set.of(LOGS_TOOL));
        var harness = new AgentHarness(state -> call(METRICS_TOOL), dispatcher, config);
        assertThat(harness.run(request).status()).isEqualTo(COMPLETE_ERROR);
        verifyNoInteractions(dispatcher);
    }

    @Test
    void stopsAtStepLimitEvenWithCallsRemaining() {
        var config = new HarnessConfig(1, 2, Duration.ofSeconds(30), Set.of(LOGS_TOOL));
        var harness = new AgentHarness(state -> call(LOGS_TOOL), dispatcher, config);
        assertThat(harness.run(request).status()).isEqualTo(COMPLETE_NO_PROGRESS);
        verify(dispatcher).execute(LOGS_TOOL, arguments);
    }

    @Test
    void expiredBudgetPreventsDispatch() {
        var config = new HarnessConfig(4, 2, Duration.ZERO, Set.of(LOGS_TOOL));
        var harness = new AgentHarness(state -> call(LOGS_TOOL), dispatcher, config);
        assertThat(harness.run(request).recommendation()).contains("timed out");
        verifyNoInteractions(dispatcher);
    }
}
