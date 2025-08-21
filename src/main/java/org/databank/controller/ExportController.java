package org.databank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.databank.dto.*;
import org.databank.service.ExportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/export")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ExportController {

    private final ExportService exportService;

    @PostMapping("/csv")
    public ResponseEntity<ApiResponse<ExportResponse>> exportToCsv(
            @Valid @RequestBody ExportRequest exportRequest,
            Authentication authentication) {

        ExportResponse exportResponse = exportService.exportToCsv(exportRequest, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(exportResponse, "CSV export initiated"));
    }

    @PostMapping("/excel")
    public ResponseEntity<ApiResponse<ExportResponse>> exportToExcel(
            @Valid @RequestBody ExportRequest exportRequest,
            Authentication authentication) {

        ExportResponse exportResponse = exportService.exportToExcel(exportRequest, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(exportResponse, "Excel export initiated"));
    }

    @GetMapping("/can-export")
    public ResponseEntity<ApiResponse<Boolean>> canExport(
            @RequestParam int recordCount,
            Authentication authentication) {

        boolean canExport = exportService.canExport(authentication.getName(), recordCount);
        return ResponseEntity.ok(ApiResponse.success(canExport));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PagedResponse<ExportResponse>>> getExportHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        PagedResponse<ExportResponse> history = exportService.getExportHistory(authentication.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/history/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<ExportResponse>>> getAllExportHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<ExportResponse> history = exportService.getAllExportHistory(page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/status/{exportId}")
    public ResponseEntity<ApiResponse<ExportResponse>> getExportStatus(@PathVariable Long exportId) {
        ExportResponse status = exportService.getExportStatus(exportId);
        return ResponseEntity.ok(ApiResponse.success(status));
    }

    @GetMapping("/download/{exportId}")
    public ResponseEntity<ApiResponse<String>> getDownloadUrl(@PathVariable Long exportId) {
        String downloadUrl = exportService.generateDownloadUrl(exportId);
        return ResponseEntity.ok(ApiResponse.success(downloadUrl));
    }

    @PostMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> cleanupExpiredExports() {
        exportService.cleanupExpiredExports();
        return ResponseEntity.ok(ApiResponse.success(null, "Cleanup completed"));
    }
}