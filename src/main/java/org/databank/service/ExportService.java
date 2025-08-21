package org.databank.service;

import org.databank.dto.*;
import org.springframework.stereotype.Service;

@Service
public interface ExportService {

    /**
     * Export people data to CSV format
     */
    ExportResponse exportToCsv(ExportRequest exportRequest, String userEmail);

    /**
     * Export people data to Excel format
     */
    ExportResponse exportToExcel(ExportRequest exportRequest, String userEmail);

    /**
     * Check if user can export given number of records
     */
    boolean canExport(String userEmail, int recordCount);

    /**
     * Track export activity for billing/usage tracking
     */
    void trackExport(String userEmail, int recordCount, String format);

    /**
     * Get export history for user
     */
    PagedResponse<ExportResponse> getExportHistory(String userEmail, int page, int size);

    /**
     * Get all export history (admin only)
     */
    PagedResponse<ExportResponse> getAllExportHistory(int page, int size);

    /**
     * Deduct export credits from user account
     */
    boolean deductExportCredits(String userEmail, int recordCount);

    /**
     * Get export status by ID
     */
    ExportResponse getExportStatus(Long exportId);

    /**
     * Clean up expired export files
     */
    void cleanupExpiredExports();

    /**
     * Generate download URL for completed export
     */
    String generateDownloadUrl(Long exportId);
}