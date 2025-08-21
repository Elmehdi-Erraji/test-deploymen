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
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "people", indexes = {
        @Index(name = "idx_people_first_name", columnList = "first_name"),
        @Index(name = "idx_people_last_name", columnList = "last_name"),
        @Index(name = "idx_people_title", columnList = "title"),
        @Index(name = "idx_people_email", columnList = "primary_email"),
        @Index(name = "idx_people_company_id", columnList = "company_id"),
        @Index(name = "idx_people_location_id", columnList = "location_id"),
        @Index(name = "idx_people_seniority", columnList = "seniority")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", columnDefinition = "TEXT")
    private String firstName;

    @Column(name = "last_name", columnDefinition = "TEXT")
    private String lastName;

    @Column(name = "title", length = 500, columnDefinition = "TEXT")
    private String title;

    @Column(name = "functions", length = 500, columnDefinition = "TEXT")
    private String functions;

    @Enumerated(EnumType.STRING)
    @Column(name = "seniority", length = 100)
    private SeniorityLevel seniority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @Column(name = "primary_email", columnDefinition = "TEXT")
    private String primaryEmail;

    @Column(name = "email_confidence", precision = 3, scale = 2)
    private BigDecimal emailConfidence;

    @Column(name = "primary_phone", length = 50, columnDefinition = "TEXT")
    private String primaryPhone;

    @Column(name = "linkedin_url", length = 500, columnDefinition = "TEXT")
    private String linkedinUrl;

    @Column(name = "linkedin_connections")
    private Integer linkedinConnections;

    @Column(name = "job_start_date")
    private LocalDate jobStartDate;

    @Column(name = "is_enriched")
    @Builder.Default
    private Boolean isEnriched = false;

    @Column(name = "data_quality_score", precision = 3, scale = 2)
    private BigDecimal dataQualityScore;

    @Column(name = "keywords", columnDefinition = "TEXT[]")
    private String[] keywords;

    @Column(name = "departments", columnDefinition = "TEXT[]")
    private String[] departments;

    @Column(name = "email_status", columnDefinition = "TEXT")
    private String emailStatus;

    @Column(name = "mobile_phone", length = 50, columnDefinition = "TEXT")
    private String mobilePhone;

    @Column(name = "corporate_phone", length = 50, columnDefinition = "TEXT")
    private String corporatePhone;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum SeniorityLevel {
        ENTRY("Entry Level"),
        MID("Mid Level"),
        SENIOR("Senior Level"),
        EXECUTIVE("Executive Level");

        private final String displayName;

        SeniorityLevel(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        if (firstName != null && !firstName.trim().isEmpty()) {
            fullName.append(firstName.trim());
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(lastName.trim());
        }
        return fullName.length() > 0 ? fullName.toString() : "Unknown";
    }

    public String getDisplayTitle() {
        return title != null && !title.trim().isEmpty() ? title : "Unknown Title";
    }

    public boolean hasValidEmail() {
        return primaryEmail != null &&
                !primaryEmail.trim().isEmpty() &&
                primaryEmail.contains("@");
    }

    public boolean hasValidPhone() {
        return primaryPhone != null &&
                !primaryPhone.trim().isEmpty() &&
                primaryPhone.length() >= 10;
    }

    public boolean isHighQuality() {
        return dataQualityScore != null && dataQualityScore.compareTo(BigDecimal.valueOf(0.8)) >= 0;
    }

    public String getSeniorityDisplay() {
        return seniority != null ? seniority.getDisplayName() : "Unknown";
    }

    public boolean hasKeyword(String keyword) {
        return keywords != null && Arrays.asList(keywords).contains(keyword.toLowerCase());
    }

    public boolean hasAnyKeyword(List<String> keywordList) {
        if (keywords == null || keywordList == null) return false;
        return keywordList.stream().anyMatch(this::hasKeyword);
    }

    public boolean hasAllKeywords(List<String> keywordList) {
        if (keywords == null || keywordList == null) return false;
        return keywordList.stream().allMatch(this::hasKeyword);
    }
}