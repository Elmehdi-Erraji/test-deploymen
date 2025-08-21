package org.databank.service;

import org.databank.dto.KeywordCategoryDto;
import org.databank.dto.KeywordDto;
import org.databank.dto.KeywordFilterResponse;

import java.util.List;
import java.util.Map;

public interface KeywordService {
    
    /**
     * Get complete keyword taxonomy
     */
    List<KeywordCategoryDto> getKeywordTaxonomy();
    
    /**
     * Get keywords by category slug
     */
    List<KeywordDto> getKeywordsByCategory(String categorySlug);
    
    /**
     * Search keywords by name
     */
    List<KeywordDto> searchKeywords(String query);
    
    /**
     * Get trending keywords
     */
    List<KeywordDto> getTrendingKeywords(int limit);
    
    /**
     * Get featured keywords
     */
    List<KeywordDto> getFeaturedKeywords(int limit);
    
    /**
     * Get filter options for frontend
     */
    KeywordFilterResponse getFilterOptions();
    
    /**
     * Update keyword usage statistics
     */
    void updateKeywordUsage(List<String> keywords);
    
    /**
     * Extract keywords from text (job titles, descriptions)
     */
    String[] extractKeywords(String text, String context);
    
    /**
     * Get all keywords for a specific category type (e.g., management-level, department-job-function)
     */
    List<KeywordDto> getKeywordsByCategoryType(String categoryType);
    
    /**
     * Get usage statistics for keywords
     */
    Map<String, Integer> getKeywordUsageStats(List<String> keywords);
    
    /**
     * Get popular keywords based on usage count
     */
    List<KeywordDto> getPopularKeywords(int minUsageCount, int limit);
    
    /**
     * Validate if keywords exist in the system
     */
    boolean validateKeywords(List<String> keywords);
    
    /**
     * Get keyword suggestions based on partial input
     */
    List<KeywordDto> getKeywordSuggestions(String partialInput, int limit);
}