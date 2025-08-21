package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordFilterResponse {

    private List<KeywordCategoryDto> categories;
    private List<KeywordDto> trending;
    private List<KeywordDto> featured;
    private Map<String, Integer> usageStats;
    private Integer totalKeywords;
    private Integer totalCategories;

    public boolean hasCategories() {
        return categories != null && !categories.isEmpty();
    }

    public boolean hasTrendingKeywords() {
        return trending != null && !trending.isEmpty();
    }

    public boolean hasFeaturedKeywords() {
        return featured != null && !featured.isEmpty();
    }

    public boolean hasUsageStats() {
        return usageStats != null && !usageStats.isEmpty();
    }
}