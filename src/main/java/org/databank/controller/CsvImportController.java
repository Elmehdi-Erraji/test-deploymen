package org.databank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.databank.dto.*;
import org.databank.service.CsvImportService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class CsvImportController {

    private final CsvImportService csvImportService;

    @PostMapping(value = "/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CsvImportResponse>> importCsv(
            @RequestParam("file") MultipartFile file,
            @RequestParam("listName") String listName,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "skipDuplicates", defaultValue = "true") boolean skipDuplicates,
            @RequestParam(value = "createMissingCompanies", defaultValue = "true") boolean createMissingCompanies,
            @RequestParam(value = "createMissingLocations", defaultValue = "true") boolean createMissingLocations,
            @RequestParam(value = "validateEmails", defaultValue = "true") boolean validateEmails,
            @RequestParam(value = "duplicateStrategy", defaultValue = "SKIP") String duplicateStrategy,
            Authentication authentication) {

        CsvImportRequest request = CsvImportRequest.builder()
                .listName(listName)
                .description(description)
                .skipDuplicates(skipDuplicates)
                .createMissingCompanies(createMissingCompanies)
                .createMissingLocations(createMissingLocations)
                .validateEmails(validateEmails)
                .duplicateStrategy(duplicateStrategy)
                .build();

        CsvImportResponse response = csvImportService.importPeopleFromCsv(file, request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "CSV import started successfully"));
    }

    @PostMapping(value = "/csv/{format}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CsvImportResponse>> importCsvWithFormat(
            @PathVariable String format,
            @RequestParam("file") MultipartFile file,
            @RequestParam("listName") String listName,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "skipDuplicates", defaultValue = "true") boolean skipDuplicates,
            @RequestParam(value = "createMissingCompanies", defaultValue = "true") boolean createMissingCompanies,
            @RequestParam(value = "createMissingLocations", defaultValue = "true") boolean createMissingLocations,
            @RequestParam(value = "validateEmails", defaultValue = "true") boolean validateEmails,
            @RequestParam(value = "duplicateStrategy", defaultValue = "SKIP") String duplicateStrategy,
            Authentication authentication) {

        // Validate format
        if (!format.equalsIgnoreCase("AIDA") && !format.equalsIgnoreCase("APOLLO")) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid format. Supported formats: AIDA, APOLLO"));
        }

        CsvImportRequest request = CsvImportRequest.builder()
                .listName(listName)
                .description(description)
                .skipDuplicates(skipDuplicates)
                .createMissingCompanies(createMissingCompanies)
                .createMissingLocations(createMissingLocations)
                .validateEmails(validateEmails)
                .duplicateStrategy(duplicateStrategy)
                .build();

        CsvImportResponse response = csvImportService.importPeopleFromCsvWithFormat(file, request, authentication.getName(), format.toUpperCase());
        return ResponseEntity.ok(ApiResponse.success(response, format.toUpperCase() + " format CSV import started successfully"));
    }

    @PostMapping("/csv/validate")
    public ResponseEntity<ApiResponse<CsvValidationResponse>> validateCsv(
            @RequestParam("file") MultipartFile file) {

        CsvValidationResponse validation = csvImportService.validateCsvFile(file);
        return ResponseEntity.ok(ApiResponse.success(validation));
    }

    @GetMapping("/progress/{importId}")
    public ResponseEntity<ApiResponse<ImportProgressDto>> getImportProgress(
            @PathVariable String importId) {

        ImportProgressDto progress = csvImportService.getImportProgress(importId);
        return ResponseEntity.ok(ApiResponse.success(progress));
    }

    @GetMapping("/result/{importId}")
    public ResponseEntity<ApiResponse<CsvImportResponse>> getImportResult(
            @PathVariable String importId) {

        CsvImportResponse result = csvImportService.getImportResult(importId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/cancel/{importId}")
    public ResponseEntity<ApiResponse<Void>> cancelImport(
            @PathVariable String importId,
            Authentication authentication) {

        csvImportService.cancelImport(importId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Import cancelled successfully"));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PagedResponse<CsvImportResponse>>> getImportHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        PagedResponse<CsvImportResponse> history = csvImportService.getImportHistory(authentication.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/history/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<CsvImportResponse>>> getAllImportHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<CsvImportResponse> history = csvImportService.getAllImportHistory(page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/columns/mapping")
    public ResponseEntity<ApiResponse<CsvColumnMappingDto>> getSupportedColumns() {
        CsvColumnMappingDto mapping = csvImportService.getSupportedColumns();
        return ResponseEntity.ok(ApiResponse.success(mapping));
    }

    @GetMapping("/template")
    public ResponseEntity<ApiResponse<String>> downloadCsvTemplate() {
        // Generate sample CSV template
        String csvTemplate = "first_name,last_name,email,phone,title,company,industry,city,state,country,linkedin\n" +
                "John,Doe,john.doe@techcorp.com,+1-555-0101,Software Engineer,Tech Corp,Technology,San Francisco,CA,United States,https://linkedin.com/in/johndoe\n" +
                "Jane,Smith,jane.smith@datacorp.com,+1-555-0102,Data Analyst,Data Corp,Analytics,New York,NY,United States,https://linkedin.com/in/janesmith";

        return ResponseEntity.ok(ApiResponse.success(csvTemplate, "CSV template generated"));
    }

    @GetMapping("/template/{format}")
    public ResponseEntity<byte[]> downloadCsvTemplateByFormat(@PathVariable String format) {
        try {
            String filename;
            String templatePath;
            
            if ("AIDA".equalsIgnoreCase(format)) {
                filename = "aida_template.csv";
                templatePath = "templates/aida_template.csv";
            } else if ("APOLLO".equalsIgnoreCase(format)) {
                filename = "apollo_template.csv";
                templatePath = "templates/apollo_template.csv";
            } else {
                return ResponseEntity.badRequest()
                        .header("Content-Type", "application/json")
                        .body("{\"error\":\"Invalid format. Supported formats: AIDA, APOLLO\"}".getBytes());
            }

            Resource resource = new ClassPathResource(templatePath);
            byte[] content = resource.getContentAsByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(content.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(content);

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .header("Content-Type", "application/json")
                    .body("{\"error\":\"Failed to load template file\"}".getBytes());
        }
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ImportStatsOverviewDto>> getImportStats() {
        // This would fetch overall import statistics
        ImportStatsOverviewDto stats = ImportStatsOverviewDto.builder()
                .totalImports(1250L)
                .successfulImports(1180L)
                .failedImports(70L)
                .totalRecordsImported(2500000L)
                .averageImportTime("3.2 minutes")
                .largestImport(100000L)
                .mostActiveUser("sales@company.com")
                .build();

        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}