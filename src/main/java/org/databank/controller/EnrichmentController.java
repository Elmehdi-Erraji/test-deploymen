package org.databank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.databank.dto.*;
import org.databank.service.EnrichmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/enrichment")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class EnrichmentController {

    private final EnrichmentService enrichmentService;

    @PostMapping("/person/{personId}")
    public ResponseEntity<ApiResponse<EnrichmentResponse>> enrichPerson(
            @PathVariable Long personId,
            @RequestParam String enrichmentType,
            Authentication authentication) {

        EnrichmentResponse response = enrichmentService.enrichPerson(personId, enrichmentType, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Person enrichment initiated"));
    }

    @PostMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<EnrichmentResponse>> enrichCompany(
            @PathVariable Long companyId,
            @RequestParam String enrichmentType,
            Authentication authentication) {

        EnrichmentResponse response = enrichmentService.enrichCompany(companyId, enrichmentType, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Company enrichment initiated"));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<BulkEnrichmentResponse>> bulkEnrichPeople(
            @Valid @RequestBody BulkEnrichmentRequest request,
            Authentication authentication) {

        BulkEnrichmentResponse response = enrichmentService.bulkEnrichPeople(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Bulk enrichment initiated"));
    }

    @GetMapping("/status/{enrichmentId}")
    public ResponseEntity<ApiResponse<EnrichmentResponse>> getEnrichmentStatus(@PathVariable Long enrichmentId) {
        EnrichmentResponse response = enrichmentService.getEnrichmentStatus(enrichmentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/credits")
    public ResponseEntity<ApiResponse<EnrichmentCreditsDto>> getEnrichmentCredits(Authentication authentication) {
        EnrichmentCreditsDto credits = enrichmentService.getEnrichmentCredits(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(credits));
    }

    @GetMapping("/can-enrich")
    public ResponseEntity<ApiResponse<Boolean>> canEnrich(
            @RequestParam int creditsNeeded,
            Authentication authentication) {

        boolean canEnrich = enrichmentService.canEnrich(authentication.getName(), creditsNeeded);
        return ResponseEntity.ok(ApiResponse.success(canEnrich));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PagedResponse<EnrichmentResponse>>> getEnrichmentHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        PagedResponse<EnrichmentResponse> history = enrichmentService.getEnrichmentHistory(authentication.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/history/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<EnrichmentResponse>>> getAllEnrichmentHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<EnrichmentResponse> history = enrichmentService.getAllEnrichmentHistory(page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<EnrichmentStatsDto>> getEnrichmentStats() {
        EnrichmentStatsDto stats = enrichmentService.getEnrichmentStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}