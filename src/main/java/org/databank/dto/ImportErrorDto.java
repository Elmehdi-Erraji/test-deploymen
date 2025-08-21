package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportErrorDto {
    private Integer rowNumber;
    private String field;
    private String value;
    private String errorType;
    private String errorMessage;
    private String suggestion;
}