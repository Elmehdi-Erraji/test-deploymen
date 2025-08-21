package org.databank.service;

import org.databank.dto.*;
import org.springframework.stereotype.Service;

@Service
public interface EnrichmentService {

    /**
     * Enrich person data (email, phone, social profiles)
     */
    EnrichmentResponse enrichPerson(Long personId, String enrichmentType, String userEmail);

    /**
     * Enrich company data
     */
    EnrichmentResponse enrichCompany(Long companyId, String enrichmentType, String userEmail);

    /**
     * Bulk enrich people in a list
     */
    BulkEnrichmentResponse bulkEnrichPeople(BulkEnrichmentRequest request, String userEmail);

    /**
     * Check enrichment status
     */
    EnrichmentResponse getEnrichmentStatus(Long enrichmentId);

    /**
     * Get user's enrichment credits balance
     */
    EnrichmentCreditsDto getEnrichmentCredits(String userEmail);

    /**
     * Check if user can perform enrichment
     */
    boolean canEnrich(String userEmail, int creditsNeeded);

    /**
     * Deduct enrichment credits from user account
     */
    boolean deductEnrichmentCredits(String userEmail, int creditsUsed);

    /**
     * Get enrichment history for user
     */
    PagedResponse<EnrichmentResponse> getEnrichmentHistory(String userEmail, int page, int size);

    /**
     * Get all enrichment history (admin only)
     */
    PagedResponse<EnrichmentResponse> getAllEnrichmentHistory(int page, int size);

    /**
     * Get enrichment statistics
     */
    EnrichmentStatsDto getEnrichmentStats();
}