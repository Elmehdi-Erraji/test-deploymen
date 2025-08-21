package org.databank.controller;

import lombok.RequiredArgsConstructor;
import org.databank.dto.*;
import org.databank.repository.DashboardRepository;
import org.databank.service.PersonService;
import org.databank.service.CompanyService;
import org.databank.service.ExportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class DashboardController {

    private final PersonService personService;
    private final CompanyService companyService;
    private final ExportService exportService;
    private final DashboardRepository dashboardRepository;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getDashboardStats() {
        DashboardStatsDto stats = dashboardRepository.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }


    @GetMapping("/user-stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getUserDashboardStats(Authentication authentication) {
        // This would typically show user-specific stats like export usage, etc.
        DashboardStatsDto stats = personService.getPersonStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/admin-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getAdminDashboardStats() {
        // This would show comprehensive admin statistics
        DashboardStatsDto stats = personService.getPersonStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/export-history")
    public ResponseEntity<ApiResponse<PagedResponse<ExportResponse>>> getRecentExports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Authentication authentication) {

        PagedResponse<ExportResponse> exports = exportService.getExportHistory(authentication.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success(exports));
    }
}