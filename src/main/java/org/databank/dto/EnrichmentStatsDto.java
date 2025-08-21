package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrichmentStatsDto {
    private Long totalEnrichments;
    private Long successfulEnrichments;
    private Long failedEnrichments;
    private Long pendingEnrichments;
    private Long totalCreditsUsed;
    private Double successRate;
    private LocalDateTime lastEnrichmentAt;
    private String mostPopularType;

    public double getSuccessRate() {
        return totalEnrichments > 0 ? (double) successfulEnrichments / totalEnrichments * 100 : 0;
    }

    public double getFailureRate() {
        return totalEnrichments > 0 ? (double) failedEnrichments / totalEnrichments * 100 : 0;
    }
}