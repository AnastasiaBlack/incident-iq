package com.incidentiq.agent.decision;

import com.incidentiq.agent.InvestigationState;

public interface AgentDecisionProvider {
    AgentDecision decide(InvestigationState state);
}