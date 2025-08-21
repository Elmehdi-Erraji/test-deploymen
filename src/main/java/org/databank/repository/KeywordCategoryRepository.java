package org.databank.repository;

import org.databank.entity.KeywordCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KeywordCategoryRepository extends JpaRepository<KeywordCategory, Long> {

    @Query("SELECT kc FROM KeywordCategory kc LEFT JOIN FETCH kc.keywords WHERE kc.parent IS NULL ORDER BY kc.sortOrder")
    List<KeywordCategory> findRootCategoriesWithKeywords();

    @Query("SELECT kc FROM KeywordCategory kc WHERE kc.parent IS NULL ORDER BY kc.sortOrder")
    List<KeywordCategory> findRootCategories();

    @Query("SELECT kc FROM KeywordCategory kc LEFT JOIN FETCH kc.children WHERE kc.slug = :slug")
    Optional<KeywordCategory> findBySlugWithChildren(@Param("slug") String slug);

    @Query("SELECT kc FROM KeywordCategory kc WHERE kc.slug = :slug")
    Optional<KeywordCategory> findBySlug(@Param("slug") String slug);

    @Query("SELECT kc FROM KeywordCategory kc WHERE kc.isActive = true ORDER BY kc.sortOrder")
    List<KeywordCategory> findActiveCategories();

    @Query("SELECT kc FROM KeywordCategory kc WHERE kc.parent.id = :parentId ORDER BY kc.sortOrder")
    List<KeywordCategory> findByParentId(@Param("parentId") Long parentId);

    @Query("SELECT COUNT(kc) FROM KeywordCategory kc WHERE kc.parent IS NULL")
    long countRootCategories();

    @Query("SELECT DISTINCT kc FROM KeywordCategory kc " +
           "LEFT JOIN FETCH kc.children " +
           "WHERE kc.parent IS NULL " +
           "ORDER BY kc.sortOrder")
    List<KeywordCategory> findCompleteHierarchy();

    @Query("SELECT DISTINCT kc FROM KeywordCategory kc " +
           "LEFT JOIN FETCH kc.keywords k " +
           "WHERE kc.id IN :categoryIds")
    List<KeywordCategory> findWithKeywordsByIds(@Param("categoryIds") List<Long> categoryIds);
}