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
public class ExportResponse {
    private String fileName;
    private String downloadUrl;
    private long recordCount;
    private String format;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private String status;
    private long fileSizeBytes;
    private String errorMessage;

    public boolean isReady() {
        return "COMPLETED".equalsIgnoreCase(status);
    }

    public boolean hasError() {
        return "FAILED".equalsIgnoreCase(status);
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
}