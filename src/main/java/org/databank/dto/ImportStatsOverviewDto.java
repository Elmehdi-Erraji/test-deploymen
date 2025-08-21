package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportStatsOverviewDto {
    private Long totalImports;
    private Long successfulImports;
    private Long failedImports;
    private Long totalRecordsImported;
    private String averageImportTime;
    private Long largestImport;
    private String mostActiveUser;
    private Double successRate;

    public double getSuccessRate() {
        return totalImports > 0 ? (double) successfulImports / totalImports * 100.0 : 0.0;
    }
}