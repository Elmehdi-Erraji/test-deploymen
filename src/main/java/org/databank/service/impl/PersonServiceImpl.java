package org.databank.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.dto.*;
import org.databank.entity.Person;
import org.databank.entity.User;
import org.databank.exception.ResourceNotFoundException;
import org.databank.mapper.PersonMapper;
import org.databank.repository.PersonRepository;
import org.databank.repository.UserRepository;
import org.databank.service.PersonService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final UserRepository userRepository;
    private final PersonMapper personMapper;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> searchPeople(SearchRequest searchRequest, String userRole) {
        log.info("Searching people with criteria: {}", searchRequest);

        Page<Person> peoplePage;

        if (searchRequest.hasSearchTerm()) {
            // Use full-text search (native query) - needs column mapping
            String sortColumn = mapSortColumnForNativeQuery(searchRequest.getSortBy());
            Sort sort = Sort.by(Sort.Direction.fromString(searchRequest.getSortDirection()), sortColumn);
            Pageable pageable = PageRequest.of(searchRequest.getPage(), searchRequest.getSize(), sort);
            peoplePage = personRepository.searchPeopleFullText(searchRequest.getSearchTerm(), pageable);
        } else if (searchRequest.hasKeywordFilters()) {
            // Handle keyword filtering with native queries - needs column mapping
            String sortColumn = mapSortColumnForNativeQuery(searchRequest.getSortBy());
            Sort sort = Sort.by(Sort.Direction.fromString(searchRequest.getSortDirection()), sortColumn);
            Pageable pageable = PageRequest.of(searchRequest.getPage(), searchRequest.getSize(), sort);
            peoplePage = handleKeywordSearch(searchRequest, pageable);
        } else {
            // Use specification-based search for complex filters (JPA query) - use original property names
            Sort sort = Sort.by(Sort.Direction.fromString(searchRequest.getSortDirection()), searchRequest.getSortBy());
            Pageable pageable = PageRequest.of(searchRequest.getPage(), searchRequest.getSize(), sort);
            Specification<Person> spec = buildPersonSpecification(searchRequest);
            peoplePage = personRepository.findAll(spec, pageable);
        }

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());

        return PagedResponse.<PersonDto>builder()
                .content(peopleDto)
                .page(peoplePage.getNumber())
                .size(peoplePage.getSize())
                .totalElements(peoplePage.getTotalElements())
                .totalPages(peoplePage.getTotalPages())
                .first(peoplePage.isFirst())
                .last(peoplePage.isLast())
                .empty(peoplePage.isEmpty())
                .numberOfElements(peoplePage.getNumberOfElements())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PersonDto findById(Long id) {
        log.info("Finding person by ID: {}", id);

        Person person = personRepository.findByIdWithCompanyAndLocation(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person", "id", id));

        return personMapper.toDto(person);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> findByCompanyId(Long companyId, int page, int size) {
        log.info("Finding people by company ID: {}", companyId);

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> peoplePage = personRepository.findByCompanyId(companyId, pageable);

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());

        return createPagedResponse(peoplePage, peopleDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> findByLocationId(Long locationId, int page, int size) {
        log.info("Finding people by location ID: {}", locationId);

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> peoplePage = personRepository.findByLocationId(locationId, pageable);

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());

        return createPagedResponse(peoplePage, peopleDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> findBySeniority(Person.SeniorityLevel seniority, int page, int size) {
        log.info("Finding people by seniority: {}", seniority);

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> peoplePage = personRepository.findBySeniority(seniority, pageable);

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());

        return createPagedResponse(peoplePage, peopleDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> findPeopleWithEmails(int page, int size) {
        log.info("Finding people with emails");

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> peoplePage = personRepository.findPeopleWithValidEmails(pageable);

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());

        return createPagedResponse(peoplePage, peopleDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> findEnrichedPeople(int page, int size) {
        log.info("Finding enriched people");

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> peoplePage = personRepository.findEnrichedPeople(pageable);

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());

        return createPagedResponse(peoplePage, peopleDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> findHighQualityPeople(Double minScore, int page, int size) {
        log.info("Finding high quality people with min score: {}", minScore);

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> peoplePage = personRepository.findHighQualityPeople(minScore, pageable);

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());

        return createPagedResponse(peoplePage, peopleDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonDto> findByIds(List<Long> ids) {
        log.info("Finding people by IDs: {}", ids);

        List<Person> people = personRepository.findByIdInWithCompanyAndLocation(ids);
        return personMapper.toDtoList(people);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canExport(String userEmail, int recordCount) {
        log.info("Checking export permission for user: {} with record count: {}", userEmail, recordCount);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        return user.canExport(recordCount);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsDto getPersonStats() {
        log.info("Getting person statistics");

        Long totalPeople = personRepository.getTotalPeopleCount();
        Long enrichedPeople = personRepository.getEnrichedPeopleCount();
        Long peopleWithEmail = personRepository.getPeopleWithEmailCount();
        Long peopleWithPhone = personRepository.getPeopleWithPhoneCount();

        return DashboardStatsDto.builder()
                .totalPeople(totalPeople)
                .enrichedPeople(enrichedPeople)
                .peopleWithEmail(peopleWithEmail)
                .peopleWithPhone(peopleWithPhone)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Long countByCompanyId(Long companyId) {
        log.info("Counting people by company ID: {}", companyId);
        return personRepository.countByCompanyId(companyId);
    }

    // Helper methods
    private PagedResponse<PersonDto> createPagedResponse(Page<Person> peoplePage, List<PersonDto> peopleDto) {
        return PagedResponse.<PersonDto>builder()
                .content(peopleDto)
                .page(peoplePage.getNumber())
                .size(peoplePage.getSize())
                .totalElements(peoplePage.getTotalElements())
                .totalPages(peoplePage.getTotalPages())
                .first(peoplePage.isFirst())
                .last(peoplePage.isLast())
                .empty(peoplePage.isEmpty())
                .numberOfElements(peoplePage.getNumberOfElements())
                .build();
    }

    private Specification<Person> buildPersonSpecification(SearchRequest searchRequest) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            // Name filters
            if (searchRequest.getFirstName() != null && !searchRequest.getFirstName().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("firstName")),
                        "%" + searchRequest.getFirstName().toLowerCase() + "%"
                ));
            }

            if (searchRequest.getLastName() != null && !searchRequest.getLastName().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("lastName")),
                        "%" + searchRequest.getLastName().toLowerCase() + "%"
                ));
            }

            // Title filter
            if (searchRequest.getTitle() != null && !searchRequest.getTitle().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")),
                        "%" + searchRequest.getTitle().toLowerCase() + "%"
                ));
            }

            // Functions filter
            if (searchRequest.getFunctions() != null && !searchRequest.getFunctions().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("functions")),
                        "%" + searchRequest.getFunctions().toLowerCase() + "%"
                ));
            }

            // Company filters
            if (searchRequest.getCompanyId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("company").get("id"), searchRequest.getCompanyId()));
            }

            if (searchRequest.getCompanyName() != null && !searchRequest.getCompanyName().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("company").get("name")),
                        "%" + searchRequest.getCompanyName().toLowerCase() + "%"
                ));
            }

            if (searchRequest.getIndustry() != null && !searchRequest.getIndustry().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("company").get("industry")),
                        "%" + searchRequest.getIndustry().toLowerCase() + "%"
                ));
            }

            // Location filters
            if (searchRequest.getLocationId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("location").get("id"), searchRequest.getLocationId()));
            }

            if (searchRequest.getCity() != null && !searchRequest.getCity().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("location").get("city")),
                        "%" + searchRequest.getCity().toLowerCase() + "%"
                ));
            }

            if (searchRequest.getState() != null && !searchRequest.getState().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("location").get("state")),
                        "%" + searchRequest.getState().toLowerCase() + "%"
                ));
            }

            if (searchRequest.getCountry() != null && !searchRequest.getCountry().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("location").get("country")),
                        "%" + searchRequest.getCountry().toLowerCase() + "%"
                ));
            }

            // Seniority filter
            if (searchRequest.getSeniority() != null) {
                predicates.add(criteriaBuilder.equal(root.get("seniority"), searchRequest.getSeniority()));
            }

            if (searchRequest.getSeniorityLevels() != null && !searchRequest.getSeniorityLevels().isEmpty()) {
                predicates.add(root.get("seniority").in(searchRequest.getSeniorityLevels()));
            }

            // Contact filters
            if (searchRequest.getHasEmail() != null) {
                if (searchRequest.getHasEmail()) {
                    predicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("primaryEmail")),
                            criteriaBuilder.notEqual(root.get("primaryEmail"), "")
                    ));
                } else {
                    predicates.add(criteriaBuilder.or(
                            criteriaBuilder.isNull(root.get("primaryEmail")),
                            criteriaBuilder.equal(root.get("primaryEmail"), "")
                    ));
                }
            }

            if (searchRequest.getHasPhone() != null) {
                if (searchRequest.getHasPhone()) {
                    predicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("primaryPhone")),
                            criteriaBuilder.notEqual(root.get("primaryPhone"), "")
                    ));
                } else {
                    predicates.add(criteriaBuilder.or(
                            criteriaBuilder.isNull(root.get("primaryPhone")),
                            criteriaBuilder.equal(root.get("primaryPhone"), "")
                    ));
                }
            }

            if (searchRequest.getHasLinkedin() != null) {
                if (searchRequest.getHasLinkedin()) {
                    predicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("linkedinUrl")),
                            criteriaBuilder.notEqual(root.get("linkedinUrl"), "")
                    ));
                } else {
                    predicates.add(criteriaBuilder.or(
                            criteriaBuilder.isNull(root.get("linkedinUrl")),
                            criteriaBuilder.equal(root.get("linkedinUrl"), "")
                    ));
                }
            }

            // Quality filters
            if (searchRequest.getIsEnriched() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isEnriched"), searchRequest.getIsEnriched()));
            }

            if (searchRequest.getMinDataQualityScore() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("dataQualityScore"), searchRequest.getMinDataQualityScore()
                ));
            }

            // Keyword filters
            if (searchRequest.hasKeywordFilters()) {
                addKeywordFilters(predicates, criteriaBuilder, root, searchRequest);
            }

            return criteriaBuilder.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    private void addKeywordFilters(java.util.ArrayList<jakarta.persistence.criteria.Predicate> predicates,
                                   jakarta.persistence.criteria.CriteriaBuilder criteriaBuilder,
                                   jakarta.persistence.criteria.Root<Person> root,
                                   SearchRequest searchRequest) {
        
        // For keyword filters, we'll use native queries in a separate method
        // Skip complex keyword filtering in Criteria API since it requires PostgreSQL-specific functions
    }

    // Additional keyword-based methods for PersonService interface

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> findByKeyword(String keyword, int page, int size) {
        log.info("Finding people by keyword: {}", keyword);

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> peoplePage = personRepository.findByKeyword(keyword, pageable);

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());
        return createPagedResponse(peoplePage, peopleDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PersonDto> findByManagementLevel(String level, int page, int size) {
        log.info("Finding people by management level: {}", level);

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> peoplePage = personRepository.findByManagementLevels(new String[]{level}, pageable);

        List<PersonDto> peopleDto = personMapper.toDtoList(peoplePage.getContent());
        return createPagedResponse(peoplePage, peopleDto);
    }

    private Page<Person> handleKeywordSearch(SearchRequest searchRequest, Pageable pageable) {
        // For now, use a simple approach - if both management levels and departments are specified,
        // combine them into a single array and search for ANY match
        
        if (searchRequest.getManagementLevels() != null && !searchRequest.getManagementLevels().isEmpty()) {
            String[] levels = searchRequest.getManagementLevels().toArray(new String[0]);
            return personRepository.findByManagementLevels(levels, pageable);
        }
        
        if (searchRequest.getDepartments() != null && !searchRequest.getDepartments().isEmpty()) {
            String[] departments = searchRequest.getDepartments().toArray(new String[0]);
            return personRepository.findByDepartments(departments, pageable);
        }
        
        if (searchRequest.getJobFunctions() != null && !searchRequest.getJobFunctions().isEmpty()) {
            String[] functions = searchRequest.getJobFunctions().toArray(new String[0]);
            return personRepository.findByDepartments(functions, pageable); // Reuse the same method
        }
        
        if (searchRequest.getKeywords() != null && !searchRequest.getKeywords().isEmpty()) {
            String[] keywords = searchRequest.getKeywords().toArray(new String[0]);
            return personRepository.findByAllKeywords(keywords, pageable);
        }
        
        if (searchRequest.getKeywordSearch() != null && !searchRequest.getKeywordSearch().trim().isEmpty()) {
            return personRepository.searchByKeywordText(searchRequest.getKeywordSearch().trim(), pageable);
        }
        
        // Fallback to empty result
        return Page.empty(pageable);
    }

    /**
     * Map JPA property names to database column names for native queries
     */
    private String mapSortColumnForNativeQuery(String jpaProperty) {
        return switch (jpaProperty) {
            case "lastName" -> "last_name";
            case "firstName" -> "first_name";
            case "primaryEmail" -> "primary_email";
            case "primaryPhone" -> "primary_phone";
            case "dataQualityScore" -> "data_quality_score";
            case "isEnriched" -> "is_enriched";
            case "createdAt" -> "created_at";
            case "updatedAt" -> "updated_at";
            default -> jpaProperty; // Return as-is for columns that match
        };
    }
}