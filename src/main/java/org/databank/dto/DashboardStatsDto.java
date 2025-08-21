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
public class DashboardStatsDto {
    private long totalPeople;
    private long totalCompanies;
    private long totalLocations;
    private long enrichedPeople;
    private long peopleWithEmail;
    private long peopleWithPhone;
    private long companiesWithWebsite;
    private long companiesWithLinkedin;
    private long activeUsers;
    private long adminUsers;
    private long totalExports;
    private long totalEnrichments;
    private LocalDateTime lastUpdated;

    // Computed percentages
    private double enrichmentPercentage;
    private double emailPercentage;
    private double phonePercentage;
    private double companyWebsitePercentage;
    private double companyLinkedinPercentage;

    public double getEnrichmentPercentage() {
        return totalPeople > 0 ? (double) enrichedPeople / totalPeople * 100 : 0;
    }

    public double getEmailPercentage() {
        return totalPeople > 0 ? (double) peopleWithEmail / totalPeople * 100 : 0;
    }

    public double getPhonePercentage() {
        return totalPeople > 0 ? (double) peopleWithPhone / totalPeople * 100 : 0;
    }

    public double getCompanyWebsitePercentage() {
        return totalCompanies > 0 ? (double) companiesWithWebsite / totalCompanies * 100 : 0;
    }

    public double getCompanyLinkedinPercentage() {
        return totalCompanies > 0 ? (double) companiesWithLinkedin / totalCompanies * 100 : 0;
    }
}