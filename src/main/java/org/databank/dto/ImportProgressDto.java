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
public class ImportProgressDto {
    private String importId;
    private String currentPhase; // "PARSING", "VALIDATING", "PROCESSING", "CREATING_LIST", "COMPLETED"
    private Long totalRows;
    private Long processedRows;
    private Double progressPercentage;
    private String estimatedTimeRemaining;
    private LocalDateTime lastUpdated;
    private String currentOperation;
}