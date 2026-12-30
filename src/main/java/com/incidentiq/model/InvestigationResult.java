package com.incidentiq.model;

import com.incidentiq.enums.InvestigationStatus;

import java.util.List;

public record InvestigationResult(
        String service,
        InvestigationStatus status,
        String suspectedRootCause,
        List<String> evidence,
        String recommendation
) {
    public InvestigationResult() {
        this("", InvestigationStatus.IN_PROGRESS, "", List.of(), "");
    }
}
