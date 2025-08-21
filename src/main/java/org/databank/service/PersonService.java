package org.databank.service;

import org.databank.dto.*;
import org.databank.entity.Person;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface PersonService {

    /**
     * Search people with filters and pagination
     */
    PagedResponse<PersonDto> searchPeople(SearchRequest searchRequest, String userRole);

    /**
     * Find person by ID with full details
     */
    PersonDto findById(Long id);

    /**
     * Find people by company ID
     */
    PagedResponse<PersonDto> findByCompanyId(Long companyId, int page, int size);

    /**
     * Find people by location ID
     */
    PagedResponse<PersonDto> findByLocationId(Long locationId, int page, int size);

    /**
     * Find people by seniority level
     */
    PagedResponse<PersonDto> findBySeniority(Person.SeniorityLevel seniority, int page, int size);

    /**
     * Find people with valid emails
     */
    PagedResponse<PersonDto> findPeopleWithEmails(int page, int size);

    /**
     * Find enriched people
     */
    PagedResponse<PersonDto> findEnrichedPeople(int page, int size);

    /**
     * Find high quality people (data quality score >= threshold)
     */
    PagedResponse<PersonDto> findHighQualityPeople(Double minScore, int page, int size);

    /**
     * Get people by IDs (for bulk operations)
     */
    List<PersonDto> findByIds(List<Long> ids);

    /**
     * Check if user can export given number of records
     */
    boolean canExport(String userEmail, int recordCount);

    /**
     * Get person statistics
     */
    DashboardStatsDto getPersonStats();

    /**
     * Count people by company
     */
    Long countByCompanyId(Long companyId);

    /**
     * Find people by specific keyword
     */
    PagedResponse<PersonDto> findByKeyword(String keyword, int page, int size);

    /**
     * Find people by management level
     */
    PagedResponse<PersonDto> findByManagementLevel(String level, int page, int size);
}