package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryStatsDto {
    private String industry;
    private Long companyCount;
    private Long employeeCount;
    private Double averageEmployees;
    private String displayName;

    public String getDisplayName() {
        return industry != null ? industry : "Unknown Industry";
    }
}