package org.databank.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.databank.entity.Person;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequest {

    @Size(min = 2, max = 100, message = "Search term must be between 2 and 100 characters")
    private String searchTerm;

    @Size(max = 50, message = "First name must be less than 50 characters")
    private String firstName;

    @Size(max = 50, message = "Last name must be less than 50 characters")
    private String lastName;

    @Size(max = 100, message = "Title must be less than 100 characters")
    private String title;

    @Size(max = 100, message = "Functions must be less than 100 characters")
    private String functions;

    private Long companyId;
    private String companyName;
    private String industry;

    private Long locationId;
    private String city;
    private String state;
    private String country;

    private Person.SeniorityLevel seniority;
    private List<Person.SeniorityLevel> seniorityLevels;

    private Boolean hasEmail;
    private Boolean hasPhone;
    private Boolean hasLinkedin;
    private Boolean isEnriched;

    private Double minDataQualityScore;

    // Keyword filtering fields
    private List<String> keywords;              // Exact keyword matches
    private List<String> managementLevels;      // Management level filter
    private List<String> departments;           // Department filter
    private List<String> jobFunctions;          // Job function filter
    private String keywordSearch;               // Partial keyword search

    @Min(value = 0, message = "Page must be non-negative")
    @Builder.Default
    private int page = 0;

    @Min(value = 1, message = "Size must be positive")
    @Max(value = 1000, message = "Size cannot exceed 1000")
    @Builder.Default
    private int size = 20;

    @Builder.Default
    private String sortBy = "lastName";

    @Builder.Default
    private String sortDirection = "ASC";

    // Helper methods
    public boolean hasSearchTerm() {
        return searchTerm != null && !searchTerm.trim().isEmpty();
    }

    public boolean hasNameFilter() {
        return (firstName != null && !firstName.trim().isEmpty()) ||
                (lastName != null && !lastName.trim().isEmpty());
    }

    public boolean hasCompanyFilter() {
        return companyId != null ||
                (companyName != null && !companyName.trim().isEmpty()) ||
                (industry != null && !industry.trim().isEmpty());
    }

    public boolean hasLocationFilter() {
        return locationId != null ||
                (city != null && !city.trim().isEmpty()) ||
                (state != null && !state.trim().isEmpty()) ||
                (country != null && !country.trim().isEmpty());
    }

    public boolean hasSeniorityFilter() {
        return seniority != null ||
                (seniorityLevels != null && !seniorityLevels.isEmpty());
    }

    public boolean hasContactFilter() {
        return hasEmail != null || hasPhone != null || hasLinkedin != null;
    }

    public boolean hasQualityFilter() {
        return minDataQualityScore != null || isEnriched != null;
    }

    // Helper methods for keyword filtering
    public boolean hasKeywordFilters() {
        return (keywords != null && !keywords.isEmpty()) ||
               (managementLevels != null && !managementLevels.isEmpty()) ||
               (departments != null && !departments.isEmpty()) ||
               (jobFunctions != null && !jobFunctions.isEmpty()) ||
               (keywordSearch != null && !keywordSearch.trim().isEmpty());
    }

    public boolean isEmpty() {
        return !hasSearchTerm() &&
                !hasNameFilter() &&
                !hasCompanyFilter() &&
                !hasLocationFilter() &&
                !hasSeniorityFilter() &&
                !hasContactFilter() &&
                !hasQualityFilter() &&
                !hasKeywordFilters() &&
                (title == null || title.trim().isEmpty()) &&
                (functions == null || functions.trim().isEmpty());
    }
}