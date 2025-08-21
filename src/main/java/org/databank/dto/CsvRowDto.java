package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsvRowDto {
    // Person fields
    private String firstName;
    private String lastName;
    private String title;
    private String functions;
    private String seniority;
    private String primaryEmail;
    private String primaryPhone;
    private String linkedinUrl;
    private Integer linkedinConnections;
    private String jobStartDate;
    private String[] departments;
    private String emailStatus;
    private String mobilePhone;
    private String corporatePhone;

    // Company fields
    private String companyName;
    private String companyDomain;
    private String industry;
    private String companyWebsite;
    private String companyLinkedin;
    private Integer employeeCount;
    private String employeeCountRange;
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

    // Location fields
    private String city;
    private String state;
    private String country;
    private String postalCode;

    // Metadata
    private Integer rowNumber;
    private boolean isValid;
    private List<String> validationErrors;

    public void addValidationError(String error) {
        if (validationErrors == null) {
            validationErrors = new ArrayList<>();
        }
        validationErrors.add(error);
        isValid = false;
    }
}