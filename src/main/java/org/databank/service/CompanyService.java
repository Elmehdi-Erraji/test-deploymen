package org.databank.service;

import org.databank.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CompanyService {

    /**
     * Search companies with filters and pagination
     */
    PagedResponse<CompanyDto> searchCompanies(CompanySearchRequest searchRequest);

    /**
     * Find company by ID with full details
     */
    CompanyDto findById(Long id);

    /**
     * Find companies by industry
     */
    PagedResponse<CompanyDto> findByIndustry(String industry, int page, int size);

    /**
     * Find companies by employee count range
     */
    PagedResponse<CompanyDto> findByEmployeeCountRange(Integer minEmployees, Integer maxEmployees, int page, int size);

    /**
     * Find companies with LinkedIn presence
     */
    PagedResponse<CompanyDto> findCompaniesWithLinkedin(int page, int size);

    /**
     * Find companies with website
     */
    PagedResponse<CompanyDto> findCompaniesWithWebsite(int page, int size);

    /**
     * Find largest companies by employee count
     */
    PagedResponse<CompanyDto> findLargestCompanies(int page, int size);

    /**
     * Get top industries with company counts
     */
    List<IndustryStatsDto> getTopIndustries(int limit);

    /**
     * Get company statistics
     */
    DashboardStatsDto getCompanyStats();

    /**
     * Get company by name (case-insensitive)
     */
    CompanyDto findByName(String name);

    /**
     * Get companies by IDs (for bulk operations)
     */
    List<CompanyDto> findByIds(List<Long> ids);
}