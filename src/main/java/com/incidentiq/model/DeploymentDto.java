package com.incidentiq.model;

public record DeploymentDto(
        String version,
        Integer poolSize) {
}
