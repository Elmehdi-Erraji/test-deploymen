package org.databank.repository;

import org.databank.entity.Company;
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
public interface CompanyRepository extends JpaRepository<Company, Long>, JpaSpecificationExecutor<Company> {

    /**
     * Full-text search for companies
     * FIXED: Removed duplicate ORDER BY clause
     */
    @Query(value = """
    SELECT c.* FROM companies c 
    WHERE to_tsvector('english', COALESCE(c.name, '') || ' ' || 
                                 COALESCE(c.industry, '') || ' ' || 
                                 COALESCE(c.description, '')) @@ plainto_tsquery('english', :searchTerm)
    """,
            countQuery = """
    SELECT COUNT(*) FROM companies c 
    WHERE to_tsvector('english', COALESCE(c.name, '') || ' ' || 
                                 COALESCE(c.industry, '') || ' ' || 
                                 COALESCE(c.description, '')) @@ plainto_tsquery('english', :searchTerm)
    """,
            nativeQuery = true)
    Page<Company> searchCompaniesFullText(@Param("searchTerm") String searchTerm, Pageable pageable);


    /**
     * Find company by name (case-insensitive)
     */
    @Query("SELECT c FROM Company c WHERE c.name ILIKE :name")
    Optional<Company> findByNameIgnoreCase(@Param("name") String name);

    /**
     * Find companies by industry
     */
    @Query("SELECT c FROM Company c WHERE c.industry ILIKE CONCAT('%', :industry, '%')")
    Page<Company> findByIndustryContaining(@Param("industry") String industry, Pageable pageable);

    /**
     * Find companies by employee count range
     */
    @Query("SELECT c FROM Company c WHERE " +
            "(:minEmployees IS NULL OR c.employeeCount >= :minEmployees) AND " +
            "(:maxEmployees IS NULL OR c.employeeCount <= :maxEmployees)")
    Page<Company> findByEmployeeCountRange(@Param("minEmployees") Integer minEmployees,
                                           @Param("maxEmployees") Integer maxEmployees,
                                           Pageable pageable);

    /**
     * Find companies by domain
     */
    @Query("SELECT c FROM Company c WHERE c.domain ILIKE CONCAT('%', :domain, '%')")
    Page<Company> findByDomainContaining(@Param("domain") String domain, Pageable pageable);

    /**
     * Find companies with LinkedIn presence
     */
    @Query("SELECT c FROM Company c WHERE c.linkedinUrl IS NOT NULL AND c.linkedinUrl != ''")
    Page<Company> findCompaniesWithLinkedin(Pageable pageable);

    /**
     * Find companies with website
     */
    @Query("SELECT c FROM Company c WHERE c.website IS NOT NULL AND c.website != ''")
    Page<Company> findCompaniesWithWebsite(Pageable pageable);

    /**
     * Get top industries
     */
    @Query("SELECT c.industry, COUNT(c) FROM Company c " +
            "WHERE c.industry IS NOT NULL " +
            "GROUP BY c.industry " +
            "ORDER BY COUNT(c) DESC")
    List<Object[]> getTopIndustries(Pageable pageable);

    /**
     * Get companies with most employees
     */
    @Query("SELECT c FROM Company c " +
            "WHERE c.employeeCount IS NOT NULL " +
            "ORDER BY c.employeeCount DESC")
    Page<Company> findLargestCompanies(Pageable pageable);

    /**
     * Get statistics
     */
    @Query("SELECT COUNT(c) FROM Company c")
    Long getTotalCompanyCount();

    @Query("SELECT COUNT(c) FROM Company c WHERE c.linkedinUrl IS NOT NULL AND c.linkedinUrl != ''")
    Long getCompaniesWithLinkedinCount();

    @Query("SELECT COUNT(c) FROM Company c WHERE c.website IS NOT NULL AND c.website != ''")
    Long getCompaniesWithWebsiteCount();

    @Query("SELECT COUNT(DISTINCT c.industry) FROM Company c WHERE c.industry IS NOT NULL")
    Long getUniqueIndustryCount();
}