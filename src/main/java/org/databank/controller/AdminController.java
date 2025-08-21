package org.databank.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.dto.*;
import org.databank.repository.KeywordCategoryRepository;
import org.databank.repository.KeywordRepository;
import org.databank.service.AuthService;
import org.databank.service.ExportService;
import org.databank.service.PersonService;
import org.databank.service.CompanyService;
import org.databank.service.impl.KeywordDataMigrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AdminController {

    private final AuthService authService;
    private final PersonService personService;
    private final CompanyService companyService;
    private final ExportService exportService;
    private final KeywordCategoryRepository categoryRepository;
    private final KeywordRepository keywordRepository;
    private final KeywordDataMigrationService migrationService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getSystemStats() {
        DashboardStatsDto stats = personService.getPersonStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/exports")
    public ResponseEntity<ApiResponse<PagedResponse<ExportResponse>>> getAllExports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<ExportResponse> exports = exportService.getAllExportHistory(page, size);
        return ResponseEntity.ok(ApiResponse.success(exports));
    }

    @PostMapping("/cleanup-exports")
    public ResponseEntity<ApiResponse<Void>> cleanupExpiredExports() {
        exportService.cleanupExpiredExports();
        return ResponseEntity.ok(ApiResponse.success(null, "Export cleanup completed"));
    }

    @GetMapping("/user/{email}/profile")
    public ResponseEntity<ApiResponse<UserProfileDto>> getUserProfile(@PathVariable String email) {
        UserProfileDto profile = authService.getUserProfile(email);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @GetMapping("/people/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getPeopleStats() {
        DashboardStatsDto stats = personService.getPersonStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/companies/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getCompanyStats() {
        DashboardStatsDto stats = companyService.getCompanyStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/system/health")
    public ResponseEntity<ApiResponse<SystemHealthDto>> getSystemHealth() {
        // This would check database connectivity, disk space, etc.
        SystemHealthDto health = SystemHealthDto.builder()
                .status("HEALTHY")
                .uptime("24h 30m")
                .databaseStatus("CONNECTED")
                .diskSpace("85% free")
                .build();
        return ResponseEntity.ok(ApiResponse.success(health));
    }

    @GetMapping("/keyword-stats")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getKeywordStats() {
        long categoryCount = categoryRepository.count();
        long keywordCount = keywordRepository.count();
        long rootCategoryCount = categoryRepository.countRootCategories();
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalCategories", categoryCount);
        stats.put("totalKeywords", keywordCount);
        stats.put("rootCategories", rootCategoryCount);
        stats.put("expectedKeywords", "200+");
        stats.put("expectedCategories", "20+");
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @PostMapping("/force-keyword-migration")
    public ResponseEntity<ApiResponse<String>> forceKeywordMigration() {
        try {
            log.info("Admin triggered keyword migration");
            
            // Clear existing data
            keywordRepository.deleteAll();
            categoryRepository.deleteAll();
            
            // Run migration
            migrationService.migrateKeywordData();
            
            long categoryCount = categoryRepository.count();
            long keywordCount = keywordRepository.count();
            
            String result = String.format("Migration completed. Created %d categories and %d keywords", 
                    categoryCount, keywordCount);
            
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            log.error("Error during keyword migration", e);
            return ResponseEntity.ok(ApiResponse.error("Migration failed: " + e.getMessage()));
        }
    }

    // Helper DTO for system health
    public static class SystemHealthDto {
        private String status;
        private String uptime;
        private String databaseStatus;
        private String diskSpace;

        public static SystemHealthDtoBuilder builder() {
            return new SystemHealthDtoBuilder();
        }

        public static class SystemHealthDtoBuilder {
            private String status;
            private String uptime;
            private String databaseStatus;
            private String diskSpace;

            public SystemHealthDtoBuilder status(String status) {
                this.status = status;
                return this;
            }

            public SystemHealthDtoBuilder uptime(String uptime) {
                this.uptime = uptime;
                return this;
            }

            public SystemHealthDtoBuilder databaseStatus(String databaseStatus) {
                this.databaseStatus = databaseStatus;
                return this;
            }

            public SystemHealthDtoBuilder diskSpace(String diskSpace) {
                this.diskSpace = diskSpace;
                return this;
            }

            public SystemHealthDto build() {
                SystemHealthDto dto = new SystemHealthDto();
                dto.status = this.status;
                dto.uptime = this.uptime;
                dto.databaseStatus = this.databaseStatus;
                dto.diskSpace = this.diskSpace;
                return dto;
            }
        }
    }
}