package com.incidentiq.service;

import com.incidentiq.LogLevel;
import com.incidentiq.enums.InvestigationStatus;
import com.incidentiq.model.DeploymentDto;
import com.incidentiq.model.IncidentRequest;
import com.incidentiq.model.LogsDto;
import com.incidentiq.model.MetricsDto;
import com.incidentiq.tool.DeploymentTool;
import com.incidentiq.tool.LogsTool;
import com.incidentiq.tool.MetricsTool;
import com.incidentiq.tool.ToolArguments;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentInvestigationServiceTest {

    @Mock
    private LogsTool logsTool;

    @Mock
    private MetricsTool metricsTool;

    @Mock
    private DeploymentTool deploymentTool;

    @InjectMocks
    private IncidentInvestigationService service;

    private final IncidentRequest request =
            new IncidentRequest(
                    "checkout-service",
                    "Investigation of checkout failures"
            );

    private final ToolArguments arguments = new ToolArguments(request.service(), null, null);

    @Test
    void shouldCompleteInvestigationWithoutIssues() {
        // Given
        mockHealthyMetrics();
        mockHealthyLogs();
        mockUnchangedDeployment();

        // When
        var result = service.investigateIncident(request);

        // Then
        assertThat(result.service()).isEqualTo("checkout-service");
        assertThat(result.status()).isEqualTo(InvestigationStatus.COMPLETE_NO_PROGRESS);
        assertThat(result.evidence()).isEmpty();
        assertThat(result.suspectedRootCause()).isEmpty();
        assertThat(result.recommendation()).isEmpty();

        verify(logsTool).getLogs(arguments);
        verify(metricsTool).getMetrics(arguments);
        verify(deploymentTool).getDeployments(arguments);
    }

    @Test
    void shouldIncludeErrorLogInEvidence() {
        // Given
        mockHealthyMetrics();
        mockUnchangedDeployment();

        when(logsTool.getLogs(arguments)).thenReturn(List.of(
                new LogsDto("Application started", LogLevel.INFO),
                new LogsDto("Connection timeout", LogLevel.ERROR)
        ));

        // When
        var result = service.investigateIncident(request);

        // Then
        assertThat(result.evidence())
                .containsExactly("Connection timeout");
    }

    @Test
    void shouldIncludeOnlyFirstErrorLogInEvidence() {
        // Given
        mockHealthyMetrics();
        mockUnchangedDeployment();

        when(logsTool.getLogs(arguments)).thenReturn(List.of(
                new LogsDto("First error", LogLevel.ERROR),
                new LogsDto("Second error", LogLevel.ERROR)
        ));

        // When
        var result = service.investigateIncident(request);

        // Then
        assertThat(result.evidence())
                .containsExactly("First error");
    }

    @ParameterizedTest
    @CsvSource({
            "500, 81, 30",
            "500, 20, 81",
            "2001, 20, 30"
    })
    void shouldIncludeMetricsWhenThresholdExceeded(
            long latency,
            double cpu,
            double connectionPool
    ) {
        // Given
        mockHealthyLogs();
        mockUnchangedDeployment();

        when(metricsTool.getMetrics(arguments)).thenReturn(
                List.of(new MetricsDto(latency, cpu, connectionPool))
        );

        // When
        var result = service.investigateIncident(request);

        // Then
        assertThat(result.evidence()).containsExactly(
                "CPU usage: " + cpu + "%",
                "Connection pool usage: " + connectionPool + "%",
                "p95 latency: " + latency + " ms"
        );
    }

    @Test
    void shouldNotIncludeMetricsAtExactThreshold() {
        // Given
        mockHealthyLogs();
        mockUnchangedDeployment();

        when(metricsTool.getMetrics(arguments)).thenReturn(
                List.of(new MetricsDto(2000, 80, 80))
        );

        // When
        var result = service.investigateIncident(request);

        // Then
        assertThat(result.evidence()).isEmpty();
    }

    @Test
    void shouldIdentifyNewDeploymentAsRootCause() {
        // Given
        mockHealthyLogs();
        mockHealthyMetrics();

        when(deploymentTool.getDeployments(arguments)).thenReturn(List.of(
                new DeploymentDto("1.1", 30),
                new DeploymentDto("2.1", 30)
        ));

        // When
        var result = service.investigateIncident(request);

        // Then
        assertThat(result.suspectedRootCause())
                .contains("New version 2.1 was deployed");

        assertThat(result.recommendation()).isEmpty();
    }

    @Test
    void shouldRecommendPoolConfigurationVerification() {
        // Given
        mockHealthyLogs();
        mockHealthyMetrics();

        when(deploymentTool.getDeployments(arguments)).thenReturn(List.of(
                new DeploymentDto("1.1", 30),
                new DeploymentDto("2.1", 5)
        ));

        // When
        var result = service.investigateIncident(request);

        // Then
        assertThat(result.suspectedRootCause())
                .contains("New version 2.1 was deployed")
                .contains("Pool size changed with deployment from 30 to 5");

        assertThat(result.recommendation())
                .isEqualTo("Verify connection pool configuration");
    }

    @Test
    void shouldInvestigateIncidentWithMultipleIssues() {
        // Given
        when(logsTool.getLogs(arguments)).thenReturn(List.of(
                new LogsDto(
                        "HikariPool connection timeout",
                        LogLevel.ERROR
                )
        ));

        when(metricsTool.getMetrics(arguments)).thenReturn(
                List.of(new MetricsDto(2400, 24, 100))
        );

        when(deploymentTool.getDeployments(arguments)).thenReturn(List.of(
                new DeploymentDto("1.1", 30),
                new DeploymentDto("2.1", 5)
        ));

        // When
        var result = service.investigateIncident(request);

        // Then
        assertThat(result.status()).isEqualTo(InvestigationStatus.COMPLETE_ROOTCAUSE_FOUND);

        assertThat(result.evidence()).containsExactly(
                "HikariPool connection timeout",
                "CPU usage: 24.0%",
                "Connection pool usage: 100.0%",
                "p95 latency: 2400 ms"
        );

        assertThat(result.suspectedRootCause())
                .contains("New version 2.1 was deployed")
                .contains("Pool size changed with deployment from 30 to 5");

        assertThat(result.recommendation())
                .isEqualTo("Verify connection pool configuration");
    }

    @Test
    void shouldReturnNoProgressWhenDeploymentHistoryIsInsufficient() {
        // Given
        mockHealthyLogs();
        mockHealthyMetrics();

        when(deploymentTool.getDeployments(arguments)).thenReturn(List.of(
                new DeploymentDto("1.1", 30)
        ));

        // When & Then
        assertThat(service.investigateIncident(request).status())
                .isEqualTo(InvestigationStatus.COMPLETE_NO_PROGRESS);
    }

    @Test
    void detectsAbnormalMetricsAfterAHealthySample() {
        mockHealthyLogs();
        mockUnchangedDeployment();
        when(metricsTool.getMetrics(arguments)).thenReturn(List.of(
                new MetricsDto(500, 20, 30), new MetricsDto(2500, 20, 30)));

        assertThat(service.investigateIncident(request).evidence())
                .contains("p95 latency: 2500 ms")
                .doesNotContain("p95 latency: 500 ms");
    }

    // Test fixtures

    private void mockHealthyMetrics() {
        when(metricsTool.getMetrics(arguments)).thenReturn(
                List.of(new MetricsDto(500, 20, 30))
        );
    }

    private void mockHealthyLogs() {
        when(logsTool.getLogs(arguments)).thenReturn(List.of(
                new LogsDto("Application started", LogLevel.INFO)
        ));
    }

    private void mockUnchangedDeployment() {
        when(deploymentTool.getDeployments(arguments)).thenReturn(List.of(
                new DeploymentDto("1.1", 30),
                new DeploymentDto("1.1", 30)
        ));
    }
}