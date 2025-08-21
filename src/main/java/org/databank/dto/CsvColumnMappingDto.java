package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsvColumnMappingDto {
    private Map<String, List<String>> supportedMappings;
    private List<String> requiredFields;
    private List<String> recommendedFields;
    private List<String> optionalFields;
}