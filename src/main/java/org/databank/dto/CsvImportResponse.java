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
public class CsvImportResponse {
    private String importId;
    private String fileName;
    private String status; // "PROCESSING", "COMPLETED", "FAILED", "PARTIAL"
    private Long totalRows;
    private Long processedRows;
    private Long successfulRows;
    private Long skippedRows;
    private Long errorRows;
    private Double progressPercentage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String listId;
    private String listName;
    private List<ImportErrorDto> errors;
    private ImportStatsDto stats;

    public boolean isCompleted() {
        return "COMPLETED".equalsIgnoreCase(status);
    }

    public boolean isFailed() {
        return "FAILED".equalsIgnoreCase(status);
    }

    public boolean isProcessing() {
        return "PROCESSING".equalsIgnoreCase(status);
    }
}