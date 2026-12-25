package com.incidentiq.model;

import java.util.List;

public record InvestigationResult(
        String service,
        String status,
        String suspectedRootCause,
        List<String> evidence,
        String recommendation
) {}