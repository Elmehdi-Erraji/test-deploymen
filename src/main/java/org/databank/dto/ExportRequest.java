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
public class ExportRequest {
    private List<Long> personIds;
    private SearchRequest searchCriteria;
    @Builder.Default
    private String format = "CSV"; // CSV, EXCEL
    private String fileName;
    @Builder.Default
    private boolean includeCompanyData = true;
    @Builder.Default
    private boolean includeLocationData = true;
    @Builder.Default
    private boolean includeContactData = true;
    private List<String> fields; // Specific fields to export

    // Validation
    public boolean hasPersonIds() {
        return personIds != null && !personIds.isEmpty();
    }

    public boolean hasSearchCriteria() {
        return searchCriteria != null && !searchCriteria.isEmpty();
    }

    public boolean isValid() {
        return hasPersonIds() || hasSearchCriteria();
    }

    public String getFileExtension() {
        return "CSV".equalsIgnoreCase(format) ? ".csv" : ".xlsx";
    }
}