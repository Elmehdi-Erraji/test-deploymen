package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkEnrichmentResponse {
    private String batchId;
    private Integer totalRequests;
    private Integer successfulRequests;
    private Integer failedRequests;
    private Integer pendingRequests;
    private Integer creditsUsed;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String status;
    private List<EnrichmentResponse> results;
    private String errorMessage;

    public boolean isCompleted() {
        return "COMPLETED".equalsIgnoreCase(status);
    }

    public double getSuccessRate() {
        return totalRequests > 0 ? (double) successfulRequests / totalRequests * 100 : 0;
    }
}