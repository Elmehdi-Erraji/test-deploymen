package org.databank.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.dto.ApiResponse;
import org.databank.dto.KeywordCategoryDto;
import org.databank.dto.KeywordDto;
import org.databank.dto.KeywordFilterResponse;
import org.databank.service.KeywordService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/keywords")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
@Slf4j
public class KeywordController {
    
    private final KeywordService keywordService;
    
    /**
     * Get complete keyword taxonomy with hierarchy
     */
    @GetMapping("/taxonomy")
    public ResponseEntity<ApiResponse<List<KeywordCategoryDto>>> getKeywordTaxonomy() {
        log.info("GET /api/keywords/taxonomy - Fetching keyword taxonomy");
        
        List<KeywordCategoryDto> taxonomy = keywordService.getKeywordTaxonomy();
        
        return ResponseEntity.ok(ApiResponse.success(taxonomy));
    }
    
    /**
     * Get all filter options for the frontend
     */
    @GetMapping("/filter-options")
    public ResponseEntity<ApiResponse<KeywordFilterResponse>> getFilterOptions() {
        log.info("GET /api/keywords/filter-options - Fetching keyword filter options");
        
        KeywordFilterResponse options = keywordService.getFilterOptions();
        
        return ResponseEntity.ok(ApiResponse.success(options));
    }
    
    /**
     * Search keywords by query string
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> searchKeywords(
            @RequestParam String query) {
        log.info("GET /api/keywords/search?query={} - Searching keywords", query);
        
        List<KeywordDto> keywords = keywordService.searchKeywords(query);
        
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }
    
    /**
     * Get keyword suggestions for autocomplete
     */
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> getKeywordSuggestions(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("GET /api/keywords/suggestions?query={}&limit={} - Getting keyword suggestions", query, limit);
        
        List<KeywordDto> suggestions = keywordService.getKeywordSuggestions(query, limit);
        
        return ResponseEntity.ok(ApiResponse.success(suggestions));
    }
    
    /**
     * Get trending keywords
     */
    @GetMapping("/trending")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> getTrendingKeywords(
            @RequestParam(defaultValue = "20") int limit) {
        log.info("GET /api/keywords/trending?limit={} - Fetching trending keywords", limit);
        
        List<KeywordDto> keywords = keywordService.getTrendingKeywords(limit);
        
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }
    
    /**
     * Get featured keywords
     */
    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> getFeaturedKeywords(
            @RequestParam(defaultValue = "20") int limit) {
        log.info("GET /api/keywords/featured?limit={} - Fetching featured keywords", limit);
        
        List<KeywordDto> keywords = keywordService.getFeaturedKeywords(limit);
        
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }
    
    /**
     * Get popular keywords based on usage count
     */
    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> getPopularKeywords(
            @RequestParam(defaultValue = "1000") int minUsageCount,
            @RequestParam(defaultValue = "20") int limit) {
        log.info("GET /api/keywords/popular?minUsageCount={}&limit={} - Fetching popular keywords", minUsageCount, limit);
        
        List<KeywordDto> keywords = keywordService.getPopularKeywords(minUsageCount, limit);
        
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }
    
    /**
     * Get keywords by category slug
     */
    @GetMapping("/category/{categorySlug}")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> getKeywordsByCategory(
            @PathVariable String categorySlug) {
        log.info("GET /api/keywords/category/{} - Fetching keywords by category", categorySlug);
        
        List<KeywordDto> keywords = keywordService.getKeywordsByCategory(categorySlug);
        
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }
    
    /**
     * Get keywords by category type (management-level, department-job-function)
     */
    @GetMapping("/type/{categoryType}")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> getKeywordsByCategoryType(
            @PathVariable String categoryType) {
        log.info("GET /api/keywords/type/{} - Fetching keywords by category type", categoryType);
        
        List<KeywordDto> keywords = keywordService.getKeywordsByCategoryType(categoryType);
        
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }
    
    /**
     * Get usage statistics for specific keywords
     */
    @PostMapping("/usage-stats")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getKeywordUsageStats(
            @RequestBody List<String> keywords) {
        log.info("POST /api/keywords/usage-stats - Getting usage stats for {} keywords", keywords.size());
        
        Map<String, Integer> stats = keywordService.getKeywordUsageStats(keywords);
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    /**
     * Update keyword usage counts (called when keywords are used in searches)
     */
    @PostMapping("/usage")
    public ResponseEntity<ApiResponse<Void>> updateKeywordUsage(
            @RequestBody List<String> keywords) {
        log.info("POST /api/keywords/usage - Updating usage count for {} keywords", keywords.size());
        
        keywordService.updateKeywordUsage(keywords);
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }
    
    /**
     * Validate that keywords exist in the system
     */
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Boolean>> validateKeywords(
            @RequestBody List<String> keywords) {
        log.info("POST /api/keywords/validate - Validating {} keywords", keywords.size());
        
        boolean isValid = keywordService.validateKeywords(keywords);
        
        return ResponseEntity.ok(ApiResponse.success(isValid));
    }
    
    /**
     * Extract keywords from text (utility endpoint for testing)
     */
    @PostMapping("/extract")
    public ResponseEntity<ApiResponse<String[]>> extractKeywords(
            @RequestParam String text,
            @RequestParam(defaultValue = "general") String context) {
        log.info("POST /api/keywords/extract - Extracting keywords from text with context: {}", context);
        
        String[] extractedKeywords = keywordService.extractKeywords(text, context);
        
        return ResponseEntity.ok(ApiResponse.success(extractedKeywords));
    }
}