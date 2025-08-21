package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.databank.entity.Person;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;
    private String title;
    private String functions;
    private Person.SeniorityLevel seniority;
    private String seniorityDisplay;
    private CompanyDto company;
    private LocationDto location;
    private String primaryEmail;
    private BigDecimal emailConfidence;
    private String primaryPhone;
    private String linkedinUrl;
    private Integer linkedinConnections;
    private LocalDate jobStartDate;
    private Boolean isEnriched;
    private BigDecimal dataQualityScore;
    private String[] keywords;
    private String[] departments;
    private String emailStatus;
    private String mobilePhone;
    private String corporatePhone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private boolean hasValidEmail;
    private boolean hasValidPhone;
    private boolean isHighQuality;
}