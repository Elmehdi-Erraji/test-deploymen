package org.databank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "keyword_categories", indexes = {
        @Index(name = "idx_keyword_categories_slug", columnList = "slug"),
        @Index(name = "idx_keyword_categories_parent", columnList = "parent_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class KeywordCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "slug", length = 100, unique = true, nullable = false)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private KeywordCategory parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<KeywordCategory> children = new ArrayList<>();

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Keyword> keywords = new ArrayList<>();


    @Convert(converter = FilterTypeConverter.class)
    @Column(name = "type", length = 20)
    @Builder.Default
    private FilterType type = FilterType.MULTI_SELECT;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum FilterType {
        SINGLE_SELECT("single-select"),
        MULTI_SELECT("multi-select");

        private final String value;

        FilterType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static FilterType fromValue(String value) {
            if (value == null) return null;
            for (FilterType type : FilterType.values()) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown FilterType value: " + value);
        }
    }

    @Converter(autoApply = true)
    public static class FilterTypeConverter implements AttributeConverter<FilterType, String> {
        @Override
        public String convertToDatabaseColumn(FilterType attribute) {
            return attribute != null ? attribute.getValue() : null;
        }

        @Override
        public FilterType convertToEntityAttribute(String dbData) {
            return FilterType.fromValue(dbData);
        }
    }

    public boolean isRoot() {
        return parent == null;
    }

    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }

    public int getKeywordCount() {
        return keywords != null ? keywords.size() : 0;
    }
}