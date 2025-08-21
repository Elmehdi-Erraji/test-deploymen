package org.databank.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanySearchRequest {

    @Size(min = 2, max = 100, message = "Search term must be between 2 and 100 characters")
    private String searchTerm;

    @Size(max = 100, message = "Company name must be less than 100 characters")
    private String name;

    @Size(max = 50, message = "Industry must be less than 50 characters")
    private String industry;

    @Size(max = 100, message = "Domain must be less than 100 characters")
    private String domain;

    private Integer minEmployees;
    private Integer maxEmployees;
    private String employeeCountRange;

    private Boolean hasWebsite;
    private Boolean hasLinkedin;

    // Keyword filtering fields
    private List<String> keywords;              // Exact keyword matches
    private List<String> industries;            // Company industry keywords
    private String keywordSearch;               // Partial keyword search

    @Min(value = 0, message = "Page must be non-negative")
    @Builder.Default
    private int page = 0;

    @Min(value = 1, message = "Size must be positive")
    @Max(value = 1000, message = "Size cannot exceed 1000")
    @Builder.Default
    private int size = 20;

    @Builder.Default
    private String sortBy = "name";

    @Builder.Default
    private String sortDirection = "ASC";

    // Helper methods
    public boolean hasSearchTerm() {
        return searchTerm != null && !searchTerm.trim().isEmpty();
    }

    public boolean hasNameFilter() {
        return name != null && !name.trim().isEmpty();
    }

    public boolean hasIndustryFilter() {
        return industry != null && !industry.trim().isEmpty();
    }

    public boolean hasDomainFilter() {
        return domain != null && !domain.trim().isEmpty();
    }

    public boolean hasEmployeeFilter() {
        return minEmployees != null || maxEmployees != null ||
                (employeeCountRange != null && !employeeCountRange.trim().isEmpty());
    }

    public boolean hasContactFilter() {
        return hasWebsite != null || hasLinkedin != null;
    }

    public boolean hasKeywordFilters() {
        return (keywords != null && !keywords.isEmpty()) ||
               (industries != null && !industries.isEmpty()) ||
               (keywordSearch != null && !keywordSearch.trim().isEmpty());
    }

    public boolean isEmpty() {
        return !hasSearchTerm() &&
                !hasNameFilter() &&
                !hasIndustryFilter() &&
                !hasDomainFilter() &&
                !hasEmployeeFilter() &&
                !hasContactFilter() &&
                !hasKeywordFilters();
    }
}