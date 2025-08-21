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

@Entity
@Table(name = "keywords", indexes = {
        @Index(name = "idx_keywords_slug", columnList = "slug"),
        @Index(name = "idx_keywords_category", columnList = "category_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Keyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "slug", length = 100, unique = true, nullable = false)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private KeywordCategory category;

    @Column(name = "aliases", columnDefinition = "TEXT[]")
    private String[] aliases;

    @Column(name = "usage_count")
    @Builder.Default
    private Integer usageCount = 0;

    @Column(name = "is_trending")
    @Builder.Default
    private Boolean isTrending = false;

    @Column(name = "is_featured")
    @Builder.Default
    private Boolean isFeatured = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public String getCategoryName() {
        return category != null ? category.getName() : null;
    }

    public boolean hasAliases() {
        return aliases != null && aliases.length > 0;
    }

    public boolean matchesText(String text) {
        if (text == null) return false;
        String lowerText = text.toLowerCase();
        
        // Check if name matches
        if (name.toLowerCase().contains(lowerText)) {
            return true;
        }

        // Check aliases
        if (aliases != null) {
            for (String alias : aliases) {
                if (alias.toLowerCase().contains(lowerText)) {
                    return true;
                }
            }
        }

        return false;
    }

    public void incrementUsage() {
        this.usageCount = (this.usageCount != null ? this.usageCount : 0) + 1;
    }
}