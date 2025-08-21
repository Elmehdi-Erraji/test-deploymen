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
public class EnrichmentCreditsDto {
    private Integer availableCredits;
    private Integer usedCredits;
    private Integer totalCredits;
    private LocalDateTime lastResetDate;
    private LocalDateTime nextResetDate;
    private Boolean isUnlimited;

    public boolean hasCredits(int needed) {
        return isUnlimited || (availableCredits != null && availableCredits >= needed);
    }

    public double getUsagePercentage() {
        if (isUnlimited || totalCredits == null || totalCredits == 0) {
            return 0.0;
        }
        return (double) usedCredits / totalCredits * 100;
    }
}