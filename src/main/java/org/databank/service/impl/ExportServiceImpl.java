package org.databank.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.dto.*;
import org.databank.entity.User;
import org.databank.exception.ExportLimitExceededException;
import org.databank.exception.ResourceNotFoundException;
import org.databank.repository.UserRepository;
import org.databank.service.ExportService;
import org.databank.service.PersonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExportServiceImpl implements ExportService {

    private final UserRepository userRepository;
    private final PersonService personService;

    @Override
    @Transactional
    public ExportResponse exportToCsv(ExportRequest exportRequest, String userEmail) {
        log.info("Initiating CSV export for user: {}", userEmail);

        // Validate export request
        if (!exportRequest.isValid()) {
            throw new IllegalArgumentException("Export request must contain either person IDs or search criteria");
        }

        // Get people to export
        List<PersonDto> people = getPeopleForExport(exportRequest);
        int recordCount = people.size();

        // Check export permissions
        if (!canExport(userEmail, recordCount)) {
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));
            throw new ExportLimitExceededException(recordCount, user.getExportLimit());
        }

        // Generate export file
        String fileName = generateFileName(exportRequest.getFileName(), "csv");
        String downloadUrl = generateDownloadUrl(fileName);

        // In a real implementation, this would:
        // 1. Generate CSV file asynchronously
        // 2. Store it in a file system or cloud storage
        // 3. Create export record in database
        // 4. Return download URL

        // Deduct export credits
        deductExportCredits(userEmail, recordCount);

        // Track export
        trackExport(userEmail, recordCount, "CSV");

        log.info("CSV export completed for user: {} with {} records", userEmail, recordCount);

        return ExportResponse.builder()
                .fileName(fileName)
                .downloadUrl(downloadUrl)
                .recordCount(recordCount)
                .format("CSV")
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .status("COMPLETED")
                .fileSizeBytes(estimateFileSize(recordCount, "CSV"))
                .build();
    }

    @Override
    @Transactional
    public ExportResponse exportToExcel(ExportRequest exportRequest, String userEmail) {
        log.info("Initiating Excel export for user: {}", userEmail);

        // Validate export request
        if (!exportRequest.isValid()) {
            throw new IllegalArgumentException("Export request must contain either person IDs or search criteria");
        }

        // Get people to export
        List<PersonDto> people = getPeopleForExport(exportRequest);
        int recordCount = people.size();

        // Check export permissions
        if (!canExport(userEmail, recordCount)) {
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));
            throw new ExportLimitExceededException(recordCount, user.getExportLimit());
        }

        // Generate export file
        String fileName = generateFileName(exportRequest.getFileName(), "xlsx");
        String downloadUrl = generateDownloadUrl(fileName);

        // Deduct export credits
        deductExportCredits(userEmail, recordCount);

        // Track export
        trackExport(userEmail, recordCount, "EXCEL");

        log.info("Excel export completed for user: {} with {} records", userEmail, recordCount);

        return ExportResponse.builder()
                .fileName(fileName)
                .downloadUrl(downloadUrl)
                .recordCount(recordCount)
                .format("EXCEL")
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .status("COMPLETED")
                .fileSizeBytes(estimateFileSize(recordCount, "EXCEL"))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canExport(String userEmail, int recordCount) {
        log.info("Checking export permission for user: {} with {} records", userEmail, recordCount);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        return user.canExport(recordCount);
    }

    @Override
    @Transactional
    public void trackExport(String userEmail, int recordCount, String format) {
        log.info("Tracking export for user: {} - {} records in {} format", userEmail, recordCount, format);

        // In a real implementation, this would save to export_requests table
        // For now, we'll just log the activity
        log.info("Export tracked successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ExportResponse> getExportHistory(String userEmail, int page, int size) {
        log.info("Getting export history for user: {}", userEmail);

        // In a real implementation, this would query the export_requests table
        // For now, return empty response with some mock data for testing
        List<ExportResponse> mockExports = new ArrayList<>();

        // Add some mock export history for demonstration
        if (page == 0) { // Only on first page
            mockExports.add(ExportResponse.builder()
                    .fileName("people_export_20250704.csv")
                    .recordCount(150L)
                    .format("CSV")
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .expiresAt(LocalDateTime.now().plusHours(23))
                    .status("COMPLETED")
                    .fileSizeBytes(75000L)
                    .downloadUrl("/api/exports/download/people_export_20250704.csv")
                    .build());

            mockExports.add(ExportResponse.builder()
                    .fileName("companies_export_20250703.xlsx")
                    .recordCount(89L)
                    .format("EXCEL")
                    .createdAt(LocalDateTime.now().minusDays(2))
                    .expiresAt(LocalDateTime.now().minusHours(1))
                    .status("EXPIRED")
                    .fileSizeBytes(45000L)
                    .build());
        }

        return PagedResponse.<ExportResponse>builder()
                .content(mockExports)
                .page(page)
                .size(size)
                .totalElements((long) mockExports.size())
                .totalPages(mockExports.isEmpty() ? 0 : 1)
                .first(page == 0)
                .last(true)
                .empty(mockExports.isEmpty())
                .numberOfElements(mockExports.size())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ExportResponse> getAllExportHistory(int page, int size) {
        log.info("Getting all export history");

        // In a real implementation, this would query the export_requests table
        // For now, return empty response with some mock admin data
        List<ExportResponse> mockExports = new ArrayList<>();

        if (page == 0) { // Only on first page
            mockExports.add(ExportResponse.builder()
                    .fileName("admin_export_20250704.csv")
                    .recordCount(5000L)
                    .format("CSV")
                    .createdAt(LocalDateTime.now().minusHours(2))
                    .expiresAt(LocalDateTime.now().plusHours(22))
                    .status("COMPLETED")
                    .fileSizeBytes(2500000L)
                    .downloadUrl("/api/exports/download/admin_export_20250704.csv")
                    .build());

            mockExports.add(ExportResponse.builder()
                    .fileName("user_export_20250704.xlsx")
                    .recordCount(250L)
                    .format("EXCEL")
                    .createdAt(LocalDateTime.now().minusHours(4))
                    .expiresAt(LocalDateTime.now().plusHours(20))
                    .status("COMPLETED")
                    .fileSizeBytes(125000L)
                    .downloadUrl("/api/exports/download/user_export_20250704.xlsx")
                    .build());
        }

        return PagedResponse.<ExportResponse>builder()
                .content(mockExports)
                .page(page)
                .size(size)
                .totalElements((long) mockExports.size())
                .totalPages(mockExports.isEmpty() ? 0 : 1)
                .first(page == 0)
                .last(true)
                .empty(mockExports.isEmpty())
                .numberOfElements(mockExports.size())
                .build();
    }

    @Override
    @Transactional
    public boolean deductExportCredits(String userEmail, int recordCount) {
        log.info("Deducting export credits for user: {} - {} records", userEmail, recordCount);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        if (user.isAdmin()) {
            log.info("Admin user - no credits deducted");
            return true;
        }

        if (user.getExportLimit() == null || user.getExportLimit() < recordCount) {
            log.warn("Insufficient export credits for user: {}", userEmail);
            return false;
        }

        // Deduct credits
        int result = userRepository.deductExportCredits(user.getId(), recordCount);
        if (result > 0) {
            log.info("Export credits deducted successfully for user: {}", userEmail);
            return true;
        } else {
            log.warn("Failed to deduct export credits for user: {}", userEmail);
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ExportResponse getExportStatus(Long exportId) {
        log.info("Getting export status for ID: {}", exportId);

        // In a real implementation, this would query the export_requests table
        // For now, return a mock response
        return ExportResponse.builder()
                .fileName("export_" + exportId + ".csv")
                .recordCount(100L)
                .format("CSV")
                .createdAt(LocalDateTime.now().minusMinutes(5))
                .expiresAt(LocalDateTime.now().plusHours(23).plusMinutes(55))
                .status("COMPLETED")
                .fileSizeBytes(50000L)
                .downloadUrl("/api/exports/download/export_" + exportId + ".csv?token=" + UUID.randomUUID())
                .build();
    }

    @Override
    @Transactional
    public void cleanupExpiredExports() {
        log.info("Cleaning up expired exports");

        // In a real implementation, this would:
        // 1. Query for expired exports from export_requests table
        // 2. Delete files from storage (filesystem or cloud)
        // 3. Update database records to mark as cleaned up
        // 4. Log cleanup statistics

        log.info("Cleanup completed - would remove expired files and update database");
    }

    @Override
    @Transactional(readOnly = true)
    public String generateDownloadUrl(Long exportId) {
        log.info("Generating download URL for export ID: {}", exportId);

        // In a real implementation, this would:
        // 1. Verify export exists and belongs to user
        // 2. Check if export is not expired
        // 3. Generate a secure, time-limited URL with token
        // 4. Return URL that can be used to download the file

        String token = UUID.randomUUID().toString();
        return "/api/exports/download/" + exportId + "?token=" + token;
    }

    // Helper methods
    private List<PersonDto> getPeopleForExport(ExportRequest exportRequest) {
        if (exportRequest.hasPersonIds()) {
            log.info("Getting people by IDs for export: {}", exportRequest.getPersonIds());
            return personService.findByIds(exportRequest.getPersonIds());
        } else if (exportRequest.hasSearchCriteria()) {
            log.info("Getting people by search criteria for export");
            SearchRequest searchRequest = exportRequest.getSearchCriteria();

            // Override pagination to get all results for export
            searchRequest.setPage(0);
            searchRequest.setSize(10000); // Max export limit - could be configurable

            PagedResponse<PersonDto> searchResult = personService.searchPeople(searchRequest, "USER");
            return searchResult.getContent();
        } else {
            throw new IllegalArgumentException("Export request must contain either person IDs or search criteria");
        }
    }

    private String generateFileName(String requestedName, String extension) {
        if (requestedName != null && !requestedName.trim().isEmpty()) {
            return sanitizeFileName(requestedName) + "." + extension;
        }

        // Generate timestamp-based filename
        String timestamp = LocalDateTime.now().toString()
                .replaceAll("[^0-9]", "")
                .substring(0, 14); // YYYYMMDDHHMMSS
        return "export_" + timestamp + "." + extension;
    }

    private String sanitizeFileName(String fileName) {
        // Remove invalid characters for file names and replace with underscore
        return fileName.replaceAll("[^a-zA-Z0-9_\\-]", "_")
                .replaceAll("_{2,}", "_") // Replace multiple underscores with single
                .toLowerCase();
    }

    private String generateDownloadUrl(String fileName) {
        // In a real implementation, this would generate a secure URL
        // with proper authentication and time-limited access
        String token = UUID.randomUUID().toString();
        return "/api/exports/download/" + fileName + "?token=" + token;
    }

    private long estimateFileSize(int recordCount, String format) {
        // Rough estimation based on format and typical record size
        if ("CSV".equalsIgnoreCase(format)) {
            return recordCount * 500L; // ~500 bytes per record in CSV
        } else if ("EXCEL".equalsIgnoreCase(format) || "XLSX".equalsIgnoreCase(format)) {
            return recordCount * 800L; // ~800 bytes per record in Excel
        }
        return recordCount * 400L; // Default estimation
    }
}