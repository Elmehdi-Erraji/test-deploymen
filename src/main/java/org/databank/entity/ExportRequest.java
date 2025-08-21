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
@Table(name = "export_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ExportRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "export_type", nullable = false, length = 50)
    private ExportType exportType;

    @Column(name = "record_count", nullable = false)
    private Integer recordCount;

    @Column(name = "file_name", columnDefinition = "TEXT")
    private String fileName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    @Builder.Default
    private ExportStatus status = ExportStatus.PROCESSING;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "download_url", length = 500, columnDefinition = "TEXT")
    private String downloadUrl;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    public enum ExportType {
        CSV("CSV Format"),
        EXCEL("Excel Format"),
        JSON("JSON Format");

        private final String displayName;

        ExportType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum ExportStatus {
        PROCESSING("Processing"),
        COMPLETED("Completed"),
        FAILED("Failed"),
        EXPIRED("Expired");

        private final String displayName;

        ExportStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public boolean isCompleted() {
        return ExportStatus.COMPLETED.equals(this.status);
    }

    public boolean isFailed() {
        return ExportStatus.FAILED.equals(this.status);
    }

    public boolean isExpired() {
        return ExportStatus.EXPIRED.equals(this.status) ||
                (expiresAt != null && LocalDateTime.now().isAfter(expiresAt));
    }
}