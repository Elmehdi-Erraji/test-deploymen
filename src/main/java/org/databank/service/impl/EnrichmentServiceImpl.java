package org.databank.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.dto.*;
import org.databank.entity.User;
import org.databank.exception.InsufficientCreditsException;
import org.databank.exception.ResourceNotFoundException;
import org.databank.repository.UserRepository;
import org.databank.service.EnrichmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnrichmentServiceImpl implements EnrichmentService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public EnrichmentResponse enrichPerson(Long personId, String enrichmentType, String userEmail) {
        log.info("Enriching person {} with type {} for user {}", personId, enrichmentType, userEmail);

        // Check if user has enough credits
        if (!canEnrich(userEmail, 1)) {
            throw new InsufficientCreditsException("Insufficient enrichment credits");
        }

        // Deduct credits
        deductEnrichmentCredits(userEmail, 1);

        // In a real implementation, this would:
        // 1. Call external enrichment APIs (Apollo, ZoomInfo, etc.)
        // 2. Update person record with enriched data
        // 3. Save enrichment request to database
        // 4. Return enriched data

        // Mock enrichment response
        EnrichedDataDto enrichedData = EnrichedDataDto.builder()
                .emails(List.of("enriched.email@company.com", "secondary@company.com"))
                .phones(List.of("+1-555-0199", "+1-555-0198"))
                .linkedinUrl("https://linkedin.com/in/enriched-profile")
                .twitterUrl("https://twitter.com/enriched_user")
                .companyWebsite("https://company.com")
                .jobTitle("Senior " + enrichmentType + " Manager")
                .department("Engineering")
                .experienceYears(5)
                .build();

        log.info("Person enrichment completed for person {} by user {}", personId, userEmail);

        return EnrichmentResponse.builder()
                .id(System.currentTimeMillis()) // Mock ID
                .personId(personId)
                .enrichmentType(enrichmentType)
                .status("COMPLETED")
                .creditsUsed(1)
                .requestedAt(LocalDateTime.now().minusMinutes(1))
                .completedAt(LocalDateTime.now())
                .enrichedData(enrichedData)
                .build();
    }

    @Override
    @Transactional
    public EnrichmentResponse enrichCompany(Long companyId, String enrichmentType, String userEmail) {
        log.info("Enriching company {} with type {} for user {}", companyId, enrichmentType, userEmail);

        // Check if user has enough credits
        if (!canEnrich(userEmail, 2)) { // Company enrichment costs 2 credits
            throw new InsufficientCreditsException("Insufficient enrichment credits");
        }

        // Deduct credits
        deductEnrichmentCredits(userEmail, 2);

        // Mock company enrichment
        EnrichedDataDto enrichedData = EnrichedDataDto.builder()
                .companyWebsite("https://enriched-company.com")
                .emails(List.of("info@enriched-company.com", "sales@enriched-company.com"))
                .phones(List.of("+1-555-0100", "+1-555-0101"))
                .linkedinUrl("https://linkedin.com/company/enriched-company")
                .build();

        log.info("Company enrichment completed for company {} by user {}", companyId, userEmail);

        return EnrichmentResponse.builder()
                .id(System.currentTimeMillis()) // Mock ID
                .companyId(companyId)
                .enrichmentType(enrichmentType)
                .status("COMPLETED")
                .creditsUsed(2)
                .requestedAt(LocalDateTime.now().minusMinutes(2))
                .completedAt(LocalDateTime.now())
                .enrichedData(enrichedData)
                .build();
    }

    @Override
    @Transactional
    public BulkEnrichmentResponse bulkEnrichPeople(BulkEnrichmentRequest request, String userEmail) {
        log.info("Bulk enriching {} people for user {}", request.getPersonIds().size(), userEmail);

        int totalRequests = request.getPersonIds().size();
        int creditsNeeded = totalRequests;

        // Apply max credits limit if specified
        if (request.getMaxCreditsToUse() != null && creditsNeeded > request.getMaxCreditsToUse()) {
            creditsNeeded = request.getMaxCreditsToUse();
            totalRequests = creditsNeeded;
        }

        // Check if user has enough credits
        if (!canEnrich(userEmail, creditsNeeded)) {
            throw new InsufficientCreditsException(creditsNeeded, getEnrichmentCredits(userEmail).getAvailableCredits());
        }

        // Process enrichments
        List<EnrichmentResponse> results = new ArrayList<>();
        int successfulRequests = 0;
        int failedRequests = 0;

        for (int i = 0; i < totalRequests; i++) {
            Long personId = request.getPersonIds().get(i);

            try {
                EnrichmentResponse response = enrichPerson(personId, request.getEnrichmentType(), userEmail);
                results.add(response);
                successfulRequests++;
            } catch (Exception e) {
                log.warn("Failed to enrich person {}: {}", personId, e.getMessage());

                if (!request.isContinueOnError()) {
                    break; // Stop on first error if continueOnError is false
                }

                results.add(EnrichmentResponse.builder()
                        .personId(personId)
                        .enrichmentType(request.getEnrichmentType())
                        .status("FAILED")
                        .errorMessage(e.getMessage())
                        .requestedAt(LocalDateTime.now())
                        .build());

                failedRequests++;
            }
        }

        String batchId = UUID.randomUUID().toString();

        log.info("Bulk enrichment completed: {} successful, {} failed", successfulRequests, failedRequests);

        return BulkEnrichmentResponse.builder()
                .batchId(batchId)
                .totalRequests(totalRequests)
                .successfulRequests(successfulRequests)
                .failedRequests(failedRequests)
                .pendingRequests(0)
                .creditsUsed(successfulRequests)
                .startedAt(LocalDateTime.now().minusMinutes(5))
                .completedAt(LocalDateTime.now())
                .status("COMPLETED")
                .results(results)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public EnrichmentResponse getEnrichmentStatus(Long enrichmentId) {
        log.info("Getting enrichment status for ID: {}", enrichmentId);

        // In a real implementation, this would query the enrichment_requests table
        return EnrichmentResponse.builder()
                .id(enrichmentId)
                .personId(123L)
                .enrichmentType("EMAIL")
                .status("COMPLETED")
                .creditsUsed(1)
                .requestedAt(LocalDateTime.now().minusMinutes(10))
                .completedAt(LocalDateTime.now().minusMinutes(8))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public EnrichmentCreditsDto getEnrichmentCredits(String userEmail) {
        log.info("Getting enrichment credits for user: {}", userEmail);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        if (user.isAdmin()) {
            return EnrichmentCreditsDto.builder()
                    .availableCredits(null)
                    .usedCredits(0)
                    .totalCredits(null)
                    .isUnlimited(true)
                    .lastResetDate(LocalDateTime.now().minusMonths(1))
                    .nextResetDate(LocalDateTime.now().plusMonths(1))
                    .build();
        }

        Integer totalCredits = user.getEnrichmentCredits() != null ? user.getEnrichmentCredits() : 100;
        Integer usedCredits = 100 - totalCredits; // Mock calculation

        return EnrichmentCreditsDto.builder()
                .availableCredits(user.getEnrichmentCredits())
                .usedCredits(usedCredits)
                .totalCredits(totalCredits)
                .isUnlimited(false)
                .lastResetDate(LocalDateTime.now().minusMonths(1))
                .nextResetDate(LocalDateTime.now().plusMonths(1))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canEnrich(String userEmail, int creditsNeeded) {
        log.info("Checking enrichment permission for user: {} with {} credits needed", userEmail, creditsNeeded);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        return user.canEnrich(creditsNeeded);
    }

    @Override
    @Transactional
    public boolean deductEnrichmentCredits(String userEmail, int creditsUsed) {
        log.info("Deducting {} enrichment credits for user: {}", creditsUsed, userEmail);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        if (user.isAdmin()) {
            log.info("Admin user - no credits deducted");
            return true;
        }

        if (user.getEnrichmentCredits() == null || user.getEnrichmentCredits() < creditsUsed) {
            log.warn("Insufficient enrichment credits for user: {}", userEmail);
            return false;
        }

        // Deduct credits
        int result = userRepository.deductEnrichmentCredits(user.getId(), creditsUsed);
        if (result > 0) {
            log.info("Enrichment credits deducted successfully for user: {}", userEmail);
            return true;
        } else {
            log.warn("Failed to deduct enrichment credits for user: {}", userEmail);
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EnrichmentResponse> getEnrichmentHistory(String userEmail, int page, int size) {
        log.info("Getting enrichment history for user: {}", userEmail);

        // Mock enrichment history for testing
        List<EnrichmentResponse> mockEnrichments = new ArrayList<>();

        if (page == 0) { // Only on first page
            mockEnrichments.add(EnrichmentResponse.builder()
                    .id(1L)
                    .personId(123L)
                    .enrichmentType("EMAIL")
                    .status("COMPLETED")
                    .creditsUsed(1)
                    .requestedAt(LocalDateTime.now().minusHours(2))
                    .completedAt(LocalDateTime.now().minusHours(2).plusMinutes(30))
                    .build());

            mockEnrichments.add(EnrichmentResponse.builder()
                    .id(2L)
                    .personId(456L)
                    .enrichmentType("PHONE")
                    .status("COMPLETED")
                    .creditsUsed(1)
                    .requestedAt(LocalDateTime.now().minusHours(4))
                    .completedAt(LocalDateTime.now().minusHours(4).plusMinutes(45))
                    .build());

            mockEnrichments.add(EnrichmentResponse.builder()
                    .id(3L)
                    .companyId(789L)
                    .enrichmentType("COMPANY")
                    .status("FAILED")
                    .creditsUsed(0)
                    .requestedAt(LocalDateTime.now().minusHours(6))
                    .errorMessage("External API temporarily unavailable")
                    .build());
        }

        return PagedResponse.<EnrichmentResponse>builder()
                .content(mockEnrichments)
                .page(page)
                .size(size)
                .totalElements((long) mockEnrichments.size())
                .totalPages(mockEnrichments.isEmpty() ? 0 : 1)
                .first(page == 0)
                .last(true)
                .empty(mockEnrichments.isEmpty())
                .numberOfElements(mockEnrichments.size())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EnrichmentResponse> getAllEnrichmentHistory(int page, int size) {
        log.info("Getting all enrichment history");

        // Mock admin view of all enrichments
        List<EnrichmentResponse> mockEnrichments = new ArrayList<>();

        if (page == 0) { // Only on first page
            mockEnrichments.add(EnrichmentResponse.builder()
                    .id(1L)
                    .personId(123L)
                    .enrichmentType("EMAIL")
                    .status("COMPLETED")
                    .creditsUsed(1)
                    .requestedAt(LocalDateTime.now().minusMinutes(30))
                    .completedAt(LocalDateTime.now().minusMinutes(25))
                    .build());

            mockEnrichments.add(EnrichmentResponse.builder()
                    .id(2L)
                    .companyId(456L)
                    .enrichmentType("COMPANY")
                    .status("COMPLETED")
                    .creditsUsed(2)
                    .requestedAt(LocalDateTime.now().minusHours(1))
                    .completedAt(LocalDateTime.now().minusMinutes(55))
                    .build());
        }

        return PagedResponse.<EnrichmentResponse>builder()
                .content(mockEnrichments)
                .page(page)
                .size(size)
                .totalElements((long) mockEnrichments.size())
                .totalPages(mockEnrichments.isEmpty() ? 0 : 1)
                .first(page == 0)
                .last(true)
                .empty(mockEnrichments.isEmpty())
                .numberOfElements(mockEnrichments.size())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public EnrichmentStatsDto getEnrichmentStats() {
        log.info("Getting enrichment statistics");

        // Mock enrichment statistics for admin dashboard
        return EnrichmentStatsDto.builder()
                .totalEnrichments(1250L)
                .successfulEnrichments(1100L)
                .failedEnrichments(150L)
                .pendingEnrichments(0L)
                .totalCreditsUsed(1350L)
                .lastEnrichmentAt(LocalDateTime.now().minusMinutes(5))
                .mostPopularType("EMAIL")
                .build();
    }
}