package com.incidentiq.agent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AgentHarnessTest {
    @Test
    void stopsWhenModelRepeatsTool() {

        DecisionProvider repeatingModel =
                (incident, evidence) ->
                        new Decision.CallTool("metrics");

        ToolDispatcher dispatcher =
                tool -> "p95 latency: 2400 ms";

        var harness = new AgentHarness(
                repeatingModel, dispatcher
        );

        AgentRun result = harness.run("Latency spike");

        assertEquals("NO_PROGRESS", result.status());
        assertEquals(1, result.evidence().size());
    }
}