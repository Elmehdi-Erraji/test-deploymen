package org.databank.service;

import org.databank.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface CsvImportService {

    /**
     * Import people from CSV file and create a list
     */
    CsvImportResponse importPeopleFromCsv(MultipartFile file, CsvImportRequest request, String userEmail);

    /**
     * Import people from CSV file with specific format (AIDA or APOLLO) and create a list
     */
    CsvImportResponse importPeopleFromCsvWithFormat(MultipartFile file, CsvImportRequest request, String userEmail, String format);

    /**
     * Get import progress by import ID
     */
    ImportProgressDto getImportProgress(String importId);

    /**
     * Get import result by import ID
     */
    CsvImportResponse getImportResult(String importId);

    /**
     * Get import history for user
     */
    PagedResponse<CsvImportResponse> getImportHistory(String userEmail, int page, int size);

    /**
     * Get all import history (admin only)
     */
    PagedResponse<CsvImportResponse> getAllImportHistory(int page, int size);

    /**
     * Cancel ongoing import
     */
    void cancelImport(String importId, String userEmail);

    /**
     * Validate CSV file structure
     */
    CsvValidationResponse validateCsvFile(MultipartFile file);

    /**
     * Get supported CSV column mappings
     */
    CsvColumnMappingDto getSupportedColumns();
}