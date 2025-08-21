package org.databank.repository;

import org.databank.entity.Keyword;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KeywordRepository extends JpaRepository<Keyword, Long> {

    @Query("SELECT k FROM Keyword k WHERE k.category.slug = :categorySlug ORDER BY k.usageCount DESC")
    List<Keyword> findByCategorySlug(@Param("categorySlug") String categorySlug);

    @Query("SELECT k FROM Keyword k WHERE k.category.id = :categoryId ORDER BY k.usageCount DESC")
    List<Keyword> findByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT k FROM Keyword k WHERE k.slug = :slug")
    Optional<Keyword> findBySlug(@Param("slug") String slug);

    @Query("SELECT k FROM Keyword k WHERE k.isTrending = true ORDER BY k.usageCount DESC")
    List<Keyword> findTrendingKeywords(Pageable pageable);

    @Query("SELECT k FROM Keyword k WHERE k.isFeatured = true ORDER BY k.usageCount DESC")
    List<Keyword> findFeaturedKeywords(Pageable pageable);

    @Query("SELECT k FROM Keyword k WHERE k.usageCount > :minCount ORDER BY k.usageCount DESC")
    List<Keyword> findPopularKeywords(@Param("minCount") Integer minCount, Pageable pageable);

    @Query(value = "SELECT * FROM keywords k WHERE " +
           "k.name ILIKE CONCAT('%', ?1, '%') OR " +
           "EXISTS (SELECT 1 FROM unnest(k.aliases) AS alias WHERE alias ILIKE CONCAT('%', ?1, '%'))", 
           nativeQuery = true)
    List<Keyword> searchKeywords(String query);

    @Query(value = "SELECT * FROM keywords k WHERE " +
           "k.name ILIKE CONCAT('%', ?1, '%') OR " +
           "EXISTS (SELECT 1 FROM unnest(k.aliases) AS alias WHERE alias ILIKE CONCAT('%', ?1, '%')) " +
           "ORDER BY k.usage_count DESC LIMIT ?#{#pageable.pageSize} OFFSET ?#{#pageable.offset}", 
           nativeQuery = true)
    List<Keyword> searchKeywordsOrderByUsage(String query, Pageable pageable);

    @Modifying
    @Query("UPDATE Keyword k SET k.usageCount = k.usageCount + 1 WHERE k.slug IN :slugs")
    void incrementUsageCount(@Param("slugs") List<String> slugs);

    @Query("SELECT k.slug, k.usageCount FROM Keyword k WHERE k.slug IN :slugs")
    List<Object[]> getUsageStats(@Param("slugs") List<String> slugs);

    @Query("SELECT COUNT(k) FROM Keyword k")
    long getTotalKeywordCount();

    @Query("SELECT k FROM Keyword k JOIN k.category c WHERE c.slug = :categorySlug AND k.name IN :names")
    List<Keyword> findByCategorySlugAndNames(@Param("categorySlug") String categorySlug, 
                                           @Param("names") List<String> names);

    @Query("SELECT DISTINCT k FROM Keyword k " +
           "LEFT JOIN FETCH k.category " +
           "WHERE k.slug IN :slugs")
    List<Keyword> findBySlugInWithCategory(@Param("slugs") List<String> slugs);
}