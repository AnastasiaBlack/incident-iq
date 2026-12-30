package com.incidentiq.controller;

import com.incidentiq.model.IncidentRequest;
import com.incidentiq.model.InvestigationResult;
import com.incidentiq.service.IncidentInvestigationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {
    @Autowired
    public IncidentInvestigationService incidentInvestigationService;

    @PostMapping("/investigate")
    public InvestigationResult analyzeIncident(@Valid @RequestBody IncidentRequest request) {
        return incidentInvestigationService.investigateIncident(request);
    }

    @PostMapping("/agentic/investigate")
    public InvestigationResult analyzeIncidentAgentically(@Valid @RequestBody IncidentRequest request) {
        return incidentInvestigationService.investigateWithAgents(request);
    }
}
