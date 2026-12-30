package com.incidentiq.agent.decision;

import com.incidentiq.enums.DecisionType;
import com.incidentiq.enums.Tool;
import com.incidentiq.model.InvestigationResult;
import com.incidentiq.tool.ToolArguments;

public record AgentDecision(
        DecisionType type,
        Tool toolName,
        ToolArguments arguments,
        InvestigationResult finalResult
) {}