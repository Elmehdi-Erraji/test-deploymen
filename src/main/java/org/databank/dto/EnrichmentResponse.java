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
public class EnrichmentResponse {
    private Long id;
    private Long personId;
    private Long companyId;
    private String enrichmentType;
    private String status;
    private Integer creditsUsed;
    private LocalDateTime requestedAt;
    private LocalDateTime completedAt;
    private String errorMessage;
    private EnrichedDataDto enrichedData;

    public boolean isCompleted() {
        return "COMPLETED".equalsIgnoreCase(status);
    }

    public boolean isFailed() {
        return "FAILED".equalsIgnoreCase(status);
    }

    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(status);
    }
}