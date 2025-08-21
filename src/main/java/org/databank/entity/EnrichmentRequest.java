package org.databank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "enrichment_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class EnrichmentRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id")
    private Person person;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "enrichment_type", nullable = false, length = 50)
    private EnrichmentType enrichmentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    @Builder.Default
    private EnrichmentStatus status = EnrichmentStatus.PENDING;

    @Column(name = "credits_used")
    @Builder.Default
    private Integer creditsUsed = 1;

    @CreatedDate
    @Column(name = "requested_at", nullable = false, updatable = false)
    private LocalDateTime requestedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    public enum EnrichmentType {
        EMAIL("Email Enrichment"),
        PHONE("Phone Enrichment"),
        SOCIAL("Social Media Enrichment"),
        COMPANY("Company Data Enrichment"),
        FULL("Full Profile Enrichment");

        private final String displayName;

        EnrichmentType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum EnrichmentStatus {
        PENDING("Pending"),
        IN_PROGRESS("In Progress"),
        COMPLETED("Completed"),
        FAILED("Failed"),
        CANCELLED("Cancelled");

        private final String displayName;

        EnrichmentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public boolean isCompleted() {
        return EnrichmentStatus.COMPLETED.equals(this.status);
    }

    public boolean isFailed() {
        return EnrichmentStatus.FAILED.equals(this.status);
    }

    public boolean isPending() {
        return EnrichmentStatus.PENDING.equals(this.status) ||
                EnrichmentStatus.IN_PROGRESS.equals(this.status);
    }
}