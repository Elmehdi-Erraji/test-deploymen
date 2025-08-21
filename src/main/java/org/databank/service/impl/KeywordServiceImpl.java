package org.databank.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.dto.KeywordCategoryDto;
import org.databank.dto.KeywordDto;
import org.databank.dto.KeywordFilterResponse;
import org.databank.entity.Keyword;
import org.databank.entity.KeywordCategory;
import org.databank.repository.KeywordCategoryRepository;
import org.databank.repository.KeywordRepository;
import org.databank.service.KeywordService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeywordServiceImpl implements KeywordService {
    
    private final KeywordCategoryRepository categoryRepository;
    private final KeywordRepository keywordRepository;
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordCategoryDto> getKeywordTaxonomy() {
        log.debug("Fetching complete keyword taxonomy");
        
        // First, get the category hierarchy without keywords
        List<KeywordCategory> rootCategories = categoryRepository.findCompleteHierarchy();
        
        // Collect all category IDs (including children)
        Set<Long> allCategoryIds = new HashSet<>();
        collectCategoryIds(rootCategories, allCategoryIds);
        
        // Fetch categories with keywords in a separate query
        Map<Long, KeywordCategory> categoriesWithKeywords = Collections.emptyMap();
        if (!allCategoryIds.isEmpty()) {
            categoriesWithKeywords = categoryRepository.findWithKeywordsByIds(new ArrayList<>(allCategoryIds))
                    .stream()
                    .collect(Collectors.toMap(KeywordCategory::getId, category -> category));
        }
        
        // Merge the keyword data
        mergeKeywordData(rootCategories, categoriesWithKeywords);
        
        return mapToKeywordCategoryDtos(rootCategories);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordDto> getKeywordsByCategory(String categorySlug) {
        log.debug("Fetching keywords for category: {}", categorySlug);
        List<Keyword> keywords = keywordRepository.findByCategorySlug(categorySlug);
        return mapToKeywordDtos(keywords);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordDto> searchKeywords(String query) {
        log.debug("Searching keywords with query: {}", query);
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Keyword> keywords = keywordRepository.searchKeywordsOrderByUsage(query.trim(), PageRequest.of(0, 50));
        return mapToKeywordDtos(keywords);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordDto> getTrendingKeywords(int limit) {
        log.debug("Fetching trending keywords, limit: {}", limit);
        List<Keyword> keywords = keywordRepository.findTrendingKeywords(PageRequest.of(0, limit));
        return mapToKeywordDtos(keywords);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordDto> getFeaturedKeywords(int limit) {
        log.debug("Fetching featured keywords, limit: {}", limit);
        List<Keyword> keywords = keywordRepository.findFeaturedKeywords(PageRequest.of(0, limit));
        return mapToKeywordDtos(keywords);
    }
    
    @Override
    @Transactional(readOnly = true)
    public KeywordFilterResponse getFilterOptions() {
        log.debug("Fetching keyword filter options");
        
        List<KeywordCategoryDto> categories = getKeywordTaxonomy();
        List<KeywordDto> trending = getTrendingKeywords(10);
        List<KeywordDto> featured = getFeaturedKeywords(10);
        
        return KeywordFilterResponse.builder()
                .categories(categories)
                .trending(trending)
                .featured(featured)
                .totalKeywords((int) keywordRepository.getTotalKeywordCount())
                .totalCategories((int) categoryRepository.countRootCategories())
                .build();
    }
    
    @Override
    @Transactional
    public void updateKeywordUsage(List<String> keywords) {
        if (keywords != null && !keywords.isEmpty()) {
            log.debug("Updating usage count for keywords: {}", keywords);
            keywordRepository.incrementUsageCount(keywords);
        }
    }
    
    @Override
    public String[] extractKeywords(String text, String context) {
        log.debug("Extracting keywords from text, context: {}", context);
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }
        
        Set<String> extractedKeywords = new HashSet<>();
        String lowerText = text.toLowerCase();
        
        // Extract management level keywords
        extractedKeywords.addAll(extractManagementLevelKeywords(lowerText));
        
        // Extract job function keywords
        extractedKeywords.addAll(extractJobFunctionKeywords(lowerText));
        
        return extractedKeywords.toArray(new String[0]);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordDto> getKeywordsByCategoryType(String categoryType) {
        log.debug("Fetching keywords for category type: {}", categoryType);
        
        Optional<KeywordCategory> category = categoryRepository.findBySlug(categoryType);
        if (category.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Keyword> keywords = new ArrayList<>();
        
        // If it's a parent category, get keywords from all children
        if (category.get().isRoot()) {
            List<KeywordCategory> children = categoryRepository.findByParentId(category.get().getId());
            for (KeywordCategory child : children) {
                keywords.addAll(keywordRepository.findByCategoryId(child.getId()));
            }
        } else {
            keywords = keywordRepository.findByCategoryId(category.get().getId());
        }
        
        return mapToKeywordDtos(keywords);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> getKeywordUsageStats(List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) {
            return Collections.emptyMap();
        }
        
        log.debug("Fetching usage stats for keywords: {}", keywords);
        List<Object[]> stats = keywordRepository.getUsageStats(keywords);
        
        return stats.stream()
                .collect(Collectors.toMap(
                    row -> (String) row[0],
                    row -> (Integer) row[1],
                    (existing, replacement) -> existing
                ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordDto> getPopularKeywords(int minUsageCount, int limit) {
        log.debug("Fetching popular keywords, minUsageCount: {}, limit: {}", minUsageCount, limit);
        List<Keyword> keywords = keywordRepository.findPopularKeywords(minUsageCount, PageRequest.of(0, limit));
        return mapToKeywordDtos(keywords);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean validateKeywords(List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) {
            return true;
        }
        
        List<Keyword> foundKeywords = keywordRepository.findBySlugInWithCategory(keywords);
        return foundKeywords.size() == keywords.size();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordDto> getKeywordSuggestions(String partialInput, int limit) {
        log.debug("Getting keyword suggestions for: {}, limit: {}", partialInput, limit);
        if (partialInput == null || partialInput.trim().length() < 2) {
            return Collections.emptyList();
        }
        
        List<Keyword> keywords = keywordRepository.searchKeywordsOrderByUsage(partialInput.trim(), PageRequest.of(0, limit));
        return mapToKeywordDtos(keywords);
    }
    
    // Private helper methods
    
    private void collectCategoryIds(List<KeywordCategory> categories, Set<Long> categoryIds) {
        for (KeywordCategory category : categories) {
            if (category.getId() != null) {
                categoryIds.add(category.getId());
            }
            if (category.getChildren() != null && !category.getChildren().isEmpty()) {
                collectCategoryIds(category.getChildren(), categoryIds);
            }
        }
    }
    
    private void mergeKeywordData(List<KeywordCategory> categories, Map<Long, KeywordCategory> categoriesWithKeywords) {
        for (KeywordCategory category : categories) {
            KeywordCategory categoryWithKeywords = categoriesWithKeywords.get(category.getId());
            if (categoryWithKeywords != null && categoryWithKeywords.getKeywords() != null) {
                category.setKeywords(categoryWithKeywords.getKeywords());
            }
            if (category.getChildren() != null && !category.getChildren().isEmpty()) {
                mergeKeywordData(category.getChildren(), categoriesWithKeywords);
            }
        }
    }
    
    private List<KeywordCategoryDto> mapToKeywordCategoryDtos(List<KeywordCategory> categories) {
        return categories.stream()
                .map(this::mapToKeywordCategoryDto)
                .collect(Collectors.toList());
    }
    
    private KeywordCategoryDto mapToKeywordCategoryDto(KeywordCategory category) {
        if (category == null) return null;
        
        return KeywordCategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .type(category.getType() != null ? category.getType().getValue() : null)
                .sortOrder(category.getSortOrder())
                .isActive(category.getIsActive())
                .children(mapToKeywordCategoryDtos(category.getChildren()))
                .keywords(mapToKeywordDtos(category.getKeywords()))
                .totalKeywords(category.getKeywordCount())
                .build();
    }
    
    private List<KeywordDto> mapToKeywordDtos(List<Keyword> keywords) {
        return keywords.stream()
                .map(this::mapToKeywordDto)
                .collect(Collectors.toList());
    }
    
    private KeywordDto mapToKeywordDto(Keyword keyword) {
        if (keyword == null) return null;
        
        return KeywordDto.builder()
                .id(keyword.getId())
                .name(keyword.getName())
                .slug(keyword.getSlug())
                .categoryName(keyword.getCategoryName())
                .categorySlug(keyword.getCategory() != null ? keyword.getCategory().getSlug() : null)
                .aliases(keyword.getAliases())
                .usageCount(keyword.getUsageCount())
                .isTrending(keyword.getIsTrending())
                .isFeatured(keyword.getIsFeatured())
                .build();
    }
    
    private Set<String> extractManagementLevelKeywords(String text) {
        Set<String> keywords = new HashSet<>();
        
        if (text.contains("ceo") || text.contains("chief executive")) {
            keywords.add("executive");
        } else if (text.contains("cto") || text.contains("chief technology")) {
            keywords.add("executive");
        } else if (text.contains("cfo") || text.contains("chief financial")) {
            keywords.add("executive");
        } else if (text.contains("cmo") || text.contains("chief marketing")) {
            keywords.add("executive");
        } else if (text.contains("director")) {
            keywords.add("director");
        } else if (text.contains("manager")) {
            keywords.add("manager");
        } else if (text.contains("senior")) {
            keywords.add("senior");
        } else if (text.contains("junior") || text.contains("entry")) {
            keywords.add("entry");
        } else if (text.contains("head")) {
            keywords.add("head");
        } else if (text.contains("vp") || text.contains("vice president")) {
            keywords.add("vp");
        }
        
        return keywords;
    }
    
    private Set<String> extractJobFunctionKeywords(String text) {
        Set<String> keywords = new HashSet<>();
        
        if (text.contains("engineer") || text.contains("developer")) {
            keywords.add("software-development");
        } else if (text.contains("marketing")) {
            keywords.add("marketing-role");
        } else if (text.contains("sales")) {
            keywords.add("sales-role");
        } else if (text.contains("finance")) {
            keywords.add("finance-role");
        } else if (text.contains("hr") || text.contains("human resources")) {
            keywords.add("human-resources-role");
        } else if (text.contains("product")) {
            keywords.add("product-management");
        }
        
        return keywords;
    }
}