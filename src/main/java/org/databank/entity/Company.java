package org.databank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "companies", indexes = {
        @Index(name = "idx_companies_name", columnList = "name"),
        @Index(name = "idx_companies_industry", columnList = "industry"),
        @Index(name = "idx_companies_domain", columnList = "domain")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 500, columnDefinition = "TEXT")
    private String name;

    @Column(name = "domain", columnDefinition = "TEXT")
    private String domain;

    @Column(name = "industry", columnDefinition = "TEXT")
    private String industry;

    @Column(name = "employee_count")
    private Integer employeeCount;

    @Column(name = "employee_count_range", length = 50, columnDefinition = "TEXT")
    private String employeeCountRange;

    @Column(name = "website", length = 500, columnDefinition = "TEXT")
    private String website;

    @Column(name = "linkedin_url", length = 500, columnDefinition = "TEXT")
    private String linkedinUrl;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "keywords", columnDefinition = "TEXT[]")
    private String[] keywords;

    @Column(name = "vat_number", columnDefinition = "TEXT")
    private String vatNumber;

    @Column(name = "revenue", precision = 15, scale = 2)
    private BigDecimal revenue;

    @Column(name = "last_balance_sheet_date")
    private LocalDate lastBalanceSheetDate;

    @Column(name = "annual_revenue", precision = 15, scale = 2)
    private BigDecimal annualRevenue;

    @Column(name = "total_funding", precision = 15, scale = 2)
    private BigDecimal totalFunding;

    @Column(name = "latest_funding", precision = 15, scale = 2)
    private BigDecimal latestFunding;

    @Column(name = "latest_funding_amount", precision = 15, scale = 2)
    private BigDecimal latestFundingAmount;

    @Column(name = "last_raised_at")
    private LocalDate lastRaisedAt;

    @Column(name = "company_address", length = 1000, columnDefinition = "TEXT")
    private String companyAddress;

    @Column(name = "company_email", columnDefinition = "TEXT")
    private String companyEmail;

    @Column(name = "company_phone", columnDefinition = "TEXT")
    private String companyPhone;

    @Column(name = "facebook_url", length = 500, columnDefinition = "TEXT")
    private String facebookUrl;

    @Column(name = "twitter_url", length = 500, columnDefinition = "TEXT")
    private String twitterUrl;

    @Column(name = "seo_description", columnDefinition = "TEXT")
    private String seoDescription;

    @Column(name = "technologies", columnDefinition = "TEXT[]")
    private String[] technologies;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public String getEmployeeCountDisplay() {
        if (employeeCountRange != null) {
            return employeeCountRange;
        }
        if (employeeCount != null) {
            return employeeCount.toString();
        }
        return "Unknown";
    }

    public String getDisplayName() {
        return name != null ? name : "Unknown Company";
    }
}