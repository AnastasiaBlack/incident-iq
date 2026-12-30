package com.incidentiq.agent;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public class AgentHarness {

    private final DecisionProvider model;
    private final ToolDispatcher dispatcher;

    public AgentHarness(
            DecisionProvider model,
            ToolDispatcher dispatcher) {
        this.model = model;
        this.dispatcher = dispatcher;
    }

    public AgentRun run(String incident) {
        var evidence = new ArrayList<ToolResult>();
        var executed = new HashSet<String>();

        long start = System.nanoTime();
        long budget = Duration.ofSeconds(10).toNanos();

        for (int step = 0; step < 5; step++) {

            if (System.nanoTime() - start >= budget) {
                return stopped("TIME_LIMIT", evidence);
            }

            Decision decision = model.next(
                    incident, List.copyOf(evidence)
            );

            if (System.nanoTime() - start >= budget) {
                return stopped("TIME_LIMIT", evidence);
            }

            if (decision instanceof Decision.Finish finish) {
                return new AgentRun(
                        "COMPLETED",
                        finish.diagnosis(),
                        List.copyOf(evidence)
                );
            }

            var call = (Decision.CallTool) decision;

            if (!executed.add(call.toolName())) {
                return stopped("NO_PROGRESS", evidence);
            }

            String callId = UUID.randomUUID().toString();
            String result = dispatcher.execute(call.toolName());

            evidence.add(new ToolResult(
                    callId, call.toolName(), result
            ));

            if (System.nanoTime() - start >= budget) {
                return stopped("TIME_LIMIT", evidence);
            }
        }

        return stopped("STEP_LIMIT", evidence);
    }

    private AgentRun stopped(
            String reason, List<ToolResult> evidence) {
        return new AgentRun(
                reason, null, List.copyOf(evidence)
        );
    }
}
