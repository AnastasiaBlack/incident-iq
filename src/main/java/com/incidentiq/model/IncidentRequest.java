package com.incidentiq.model;

import jakarta.validation.constraints.NotBlank;

public record IncidentRequest(
        @NotBlank String service,
        @NotBlank String description
) {}
