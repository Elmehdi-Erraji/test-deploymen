package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordCategoryDto {

    private Long id;
    private String name;
    private String slug;
    private String type;
    private Integer sortOrder;
    private Boolean isActive;
    private List<KeywordCategoryDto> children;
    private List<KeywordDto> keywords;
    private Integer totalKeywords;
    private KeywordCategoryDto parent;

    public boolean isRoot() {
        return parent == null;
    }

    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }

    public boolean hasKeywords() {
        return keywords != null && !keywords.isEmpty();
    }

    public int getKeywordCount() {
        if (keywords != null) {
            return keywords.size();
        }
        return totalKeywords != null ? totalKeywords : 0;
    }
}