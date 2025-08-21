package org.databank.repository;

import org.databank.entity.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long>, JpaSpecificationExecutor<Person> {

    /**
     * Full-text search using PostgreSQL's built-in search capabilities
     * FIXED: Removed duplicate ORDER BY clause
     */
    @Query(value = """
    SELECT p.* FROM people p 
    WHERE to_tsvector('english', COALESCE(p.first_name, '') || ' ' || 
                                 COALESCE(p.last_name, '') || ' ' || 
                                 COALESCE(p.title, '') || ' ' || 
                                 COALESCE(p.functions, '')) @@ plainto_tsquery('english', :searchTerm)
    """,
            countQuery = """
    SELECT COUNT(*) FROM people p 
    WHERE to_tsvector('english', COALESCE(p.first_name, '') || ' ' || 
                                 COALESCE(p.last_name, '') || ' ' || 
                                 COALESCE(p.title, '') || ' ' || 
                                 COALESCE(p.functions, '')) @@ plainto_tsquery('english', :searchTerm)
    """,
            nativeQuery = true)
    Page<Person> searchPeopleFullText(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find person by ID with company and location loaded
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.id = :id")
    Optional<Person> findByIdWithCompanyAndLocation(@Param("id") Long id);

    /**
     * Find people by IDs with company and location loaded (for bulk operations)
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.id IN :ids")
    List<Person> findByIdInWithCompanyAndLocation(@Param("ids") List<Long> ids);

    /**
     * Find people by company ID
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.company.id = :companyId")
    Page<Person> findByCompanyId(@Param("companyId") Long companyId, Pageable pageable);

    /**
     * Find people by location ID
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.location.id = :locationId")
    Page<Person> findByLocationId(@Param("locationId") Long locationId, Pageable pageable);

    /**
     * Count people by company
     */
    @Query("SELECT COUNT(p) FROM Person p WHERE p.company.id = :companyId")
    Long countByCompanyId(@Param("companyId") Long companyId);

    /**
     * Find people with valid emails
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.primaryEmail IS NOT NULL " +
            "AND p.primaryEmail != '' " +
            "AND p.primaryEmail LIKE '%@%'")
    Page<Person> findPeopleWithValidEmails(Pageable pageable);

    /**
     * Find people by seniority level
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.seniority = :seniority")
    Page<Person> findBySeniority(@Param("seniority") Person.SeniorityLevel seniority, Pageable pageable);

    /**
     * Find enriched people
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.isEnriched = true")
    Page<Person> findEnrichedPeople(Pageable pageable);

    /**
     * Find people with high data quality scores
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.dataQualityScore >= :minScore")
    Page<Person> findHighQualityPeople(@Param("minScore") Double minScore, Pageable pageable);

    /**
     * Search people by name parts
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE (:firstName IS NULL OR p.firstName ILIKE CONCAT('%', :firstName, '%')) " +
            "AND (:lastName IS NULL OR p.lastName ILIKE CONCAT('%', :lastName, '%'))")
    Page<Person> findByNameParts(@Param("firstName") String firstName,
                                 @Param("lastName") String lastName,
                                 Pageable pageable);

    /**
     * Search people by title
     */
    @Query("SELECT p FROM Person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE p.title ILIKE CONCAT('%', :title, '%')")
    Page<Person> findByTitleContaining(@Param("title") String title, Pageable pageable);

    /**
     * Get statistics for dashboard
     */
    @Query("SELECT COUNT(p) FROM Person p")
    Long getTotalPeopleCount();

    @Query("SELECT COUNT(p) FROM Person p WHERE p.isEnriched = true")
    Long getEnrichedPeopleCount();

    @Query("SELECT COUNT(p) FROM Person p WHERE p.primaryEmail IS NOT NULL AND p.primaryEmail != ''")
    Long getPeopleWithEmailCount();

    @Query("SELECT COUNT(p) FROM Person p WHERE p.primaryPhone IS NOT NULL AND p.primaryPhone != ''")
    Long getPeopleWithPhoneCount();

    @Query("SELECT p FROM Person p WHERE p.primaryEmail ILIKE :email")
    Optional<Person> findByEmail(@Param("email") String email);

    /**
     * Find people by emails (for bulk operations during import)
     */
    @Query("SELECT p FROM Person p WHERE p.primaryEmail IN :emails")
    List<Person> findByEmailsIn(@Param("emails") List<String> emails);

    /**
     * Check if person with email exists
     */
    @Query("SELECT COUNT(p) > 0 FROM Person p WHERE p.primaryEmail ILIKE :email")
    boolean existsByEmail(@Param("email") String email);

    // Keyword-based query methods

    /**
     * Find people by exact keywords (must have ALL keywords)
     */
    @Query(value = "SELECT p.* FROM people p WHERE p.keywords @> CAST(?1 AS text[])", nativeQuery = true)
    Page<Person> findByAllKeywords(String[] keywords, Pageable pageable);

    /**
     * Find people by any keywords (must have ANY keyword)
     */
    @Query(value = "SELECT p.* FROM people p WHERE p.keywords && CAST(?1 AS text[])", nativeQuery = true)
    Page<Person> findByAnyKeywords(String[] keywords, Pageable pageable);

    /**
     * Find people by management level keywords
     */
    @Query(value = "SELECT * FROM people p WHERE p.keywords && CAST(?1 AS text[])", nativeQuery = true)
    Page<Person> findByManagementLevels(String[] levels, Pageable pageable);

    /**
     * Find people by department/function keywords
     */
    @Query(value = "SELECT * FROM people p WHERE p.keywords && CAST(?1 AS text[])", nativeQuery = true)
    Page<Person> findByDepartments(String[] departments, Pageable pageable);

    /**
     * Complex keyword search with management level and departments
     */
    @Query(value = "SELECT * FROM people p WHERE " +
           "(?1 IS NULL OR p.keywords && CAST(?1 AS text[])) " +
           "AND (?2 IS NULL OR p.keywords && CAST(?2 AS text[]))", 
           nativeQuery = true)
    Page<Person> findByKeywordFilters(String[] managementLevels,
                                      String[] departments,
                                      Pageable pageable);

    /**
     * Full-text search on keywords array
     */
    @Query(value = "SELECT p.* FROM people p WHERE array_to_string(p.keywords, ' ') ILIKE CONCAT('%', ?1, '%')", 
           nativeQuery = true)
    Page<Person> searchByKeywordText(String search, Pageable pageable);

    /**
     * Find people by specific keyword
     */
    @Query(value = "SELECT * FROM people p WHERE ?1 = ANY(p.keywords)", nativeQuery = true)
    Page<Person> findByKeyword(String keyword, Pageable pageable);

    /**
     * Get keyword usage statistics for people
     */
    @Query(value = "SELECT keyword, COUNT(*) as usage_count " +
                   "FROM (SELECT unnest(keywords) as keyword FROM people WHERE keywords IS NOT NULL) as keyword_usage " +
                   "GROUP BY keyword " +
                   "ORDER BY usage_count DESC " +
                   "LIMIT ?1", nativeQuery = true)
    List<Object[]> getKeywordUsageStats(int limit);

    /**
     * Count people by keyword
     */
    @Query(value = "SELECT COUNT(*) FROM people p WHERE ?1 = ANY(p.keywords)", nativeQuery = true)
    Long countByKeyword(String keyword);
}