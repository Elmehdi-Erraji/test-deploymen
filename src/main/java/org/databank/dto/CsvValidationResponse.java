package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsvValidationResponse {
    private boolean isValid;
    private String errorMessage;
    private List<String> detectedColumns;
    private Integer estimatedRows;
    private Long fileSizeBytes;
    private List<String> warnings;
}