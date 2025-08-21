package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyDto {
    private Long id;
    private String name;
    private String displayName;
    private String domain;
    private String industry;
    private Integer employeeCount;
    private String employeeCountRange;
    private String employeeCountDisplay;
    private String website;
    private String linkedinUrl;
    private String description;
    private String[] keywords;
    private String vatNumber;
    private BigDecimal revenue;
    private LocalDate lastBalanceSheetDate;
    private BigDecimal annualRevenue;
    private BigDecimal totalFunding;
    private BigDecimal latestFunding;
    private BigDecimal latestFundingAmount;
    private LocalDate lastRaisedAt;
    private String companyAddress;
    private String companyEmail;
    private String companyPhone;
    private String facebookUrl;
    private String twitterUrl;
    private String seoDescription;
    private String[] technologies;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long employeeTotal;

    // Computed fields
    public String getDisplayName() {
        return name != null ? name : "Unknown Company";
    }

    public String getEmployeeCountDisplay() {
        if (employeeCountRange != null) {
            return employeeCountRange;
        }
        if (employeeCount != null) {
            return employeeCount.toString();
        }
        return "Unknown";
    }
}