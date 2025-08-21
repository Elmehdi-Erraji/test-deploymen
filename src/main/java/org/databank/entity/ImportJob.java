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
@Table(name = "import_jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ImportJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "import_id", unique = true)
    private String importId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "list_name")
    private String listName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private ImportStatus status = ImportStatus.PROCESSING;

    @Column(name = "total_rows")
    private Long totalRows;

    @Column(name = "processed_rows")
    @Builder.Default
    private Long processedRows = 0L;

    @Column(name = "successful_rows")
    @Builder.Default
    private Long successfulRows = 0L;

    @Column(name = "skipped_rows")
    @Builder.Default
    private Long skippedRows = 0L;

    @Column(name = "error_rows")
    @Builder.Default
    private Long errorRows = 0L;

    @CreatedDate
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_list_id")
    private List createdList;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "import_settings", columnDefinition = "TEXT")
    private String importSettings; // JSON string of import configuration

    @Column(name = "errors_json", columnDefinition = "TEXT")
    private String errorsJson; // JSON string of error details

    public enum ImportStatus {
        PROCESSING("Processing"),
        COMPLETED("Completed"),
        FAILED("Failed"),
        PARTIAL("Partial Success");

        private final String displayName;

        ImportStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public double getProgressPercentage() {
        if (totalRows == null || totalRows == 0) return 0.0;
        return (double) processedRows / totalRows * 100.0;
    }
}