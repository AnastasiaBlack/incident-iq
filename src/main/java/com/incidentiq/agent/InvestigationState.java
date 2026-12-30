package com.incidentiq.agent;

import com.incidentiq.enums.Tool;
import com.incidentiq.model.IncidentRequest;

import java.util.ArrayList;
import java.util.List;

public class InvestigationState {

    private final IncidentRequest request;

    private final List<ToolResult> toolResults =
            new ArrayList<>();

    public InvestigationState(IncidentRequest request) {
        this.request = request;
    }

    public List<ToolResult> addResult(ToolResult toolResult) {
        this.toolResults.add(toolResult);
        return toolResults;
    }

    public List<ToolResult> getToolResults() {
        return toolResults;
    }

    public List<String> evidence() {
        return toolResults.stream().map(result -> String.valueOf(result.result())).toList();
    }

    public boolean hasResult(Tool toolName) {
        return toolResults.stream().anyMatch(t -> t.toolName().equals(toolName));
    }

    public IncidentRequest getRequest() {
        return request;
    }
}