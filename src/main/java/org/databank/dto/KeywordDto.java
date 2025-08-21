package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordDto {

    private Long id;
    private String name;
    private String slug;
    private String categoryName;
    private String categorySlug;
    private String[] aliases;
    private Integer usageCount;
    private Boolean isTrending;
    private Boolean isFeatured;

    public boolean hasAliases() {
        return aliases != null && aliases.length > 0;
    }

    public boolean isPopular() {
        return usageCount != null && usageCount > 1000;
    }

    public String getDisplayName() {
        return name != null ? name : slug;
    }
}