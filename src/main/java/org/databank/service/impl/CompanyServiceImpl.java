package org.databank.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.dto.*;
import org.databank.entity.Company;
import org.databank.exception.ResourceNotFoundException;
import org.databank.mapper.CompanyMapper;
import org.databank.repository.CompanyRepository;
import org.databank.service.CompanyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CompanyDto> searchCompanies(CompanySearchRequest searchRequest) {
        log.info("Searching companies with criteria: {}", searchRequest);

        // Create sort
        Sort sort = Sort.by(Sort.Direction.fromString(searchRequest.getSortDirection()), searchRequest.getSortBy());
        Pageable pageable = PageRequest.of(searchRequest.getPage(), searchRequest.getSize(), sort);

        Page<Company> companyPage;

        if (searchRequest.hasSearchTerm()) {
            // Use full-text search
            companyPage = companyRepository.searchCompaniesFullText(searchRequest.getSearchTerm(), pageable);
        } else {
            // Use specification-based search for complex filters
            Specification<Company> spec = buildCompanySpecification(searchRequest);
            companyPage = companyRepository.findAll(spec, pageable);
        }

        List<CompanyDto> companyDtos = companyMapper.toDtoList(companyPage.getContent());

        return PagedResponse.<CompanyDto>builder()
                .content(companyDtos)
                .page(companyPage.getNumber())
                .size(companyPage.getSize())
                .totalElements(companyPage.getTotalElements())
                .totalPages(companyPage.getTotalPages())
                .first(companyPage.isFirst())
                .last(companyPage.isLast())
                .empty(companyPage.isEmpty())
                .numberOfElements(companyPage.getNumberOfElements())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyDto findById(Long id) {
        log.info("Finding company by ID: {}", id);

        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));

        return companyMapper.toDto(company);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CompanyDto> findByIndustry(String industry, int page, int size) {
        log.info("Finding companies by industry: {}", industry);

        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companyPage = companyRepository.findByIndustryContaining(industry, pageable);

        List<CompanyDto> companyDtos = companyMapper.toDtoList(companyPage.getContent());

        return createPagedResponse(companyPage, companyDtos);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CompanyDto> findByEmployeeCountRange(Integer minEmployees, Integer maxEmployees, int page, int size) {
        log.info("Finding companies by employee range: {} - {}", minEmployees, maxEmployees);

        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companyPage = companyRepository.findByEmployeeCountRange(minEmployees, maxEmployees, pageable);

        List<CompanyDto> companyDtos = companyMapper.toDtoList(companyPage.getContent());

        return createPagedResponse(companyPage, companyDtos);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CompanyDto> findCompaniesWithLinkedin(int page, int size) {
        log.info("Finding companies with LinkedIn");

        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companyPage = companyRepository.findCompaniesWithLinkedin(pageable);

        List<CompanyDto> companyDtos = companyMapper.toDtoList(companyPage.getContent());

        return createPagedResponse(companyPage, companyDtos);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CompanyDto> findCompaniesWithWebsite(int page, int size) {
        log.info("Finding companies with website");

        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companyPage = companyRepository.findCompaniesWithWebsite(pageable);

        List<CompanyDto> companyDtos = companyMapper.toDtoList(companyPage.getContent());

        return createPagedResponse(companyPage, companyDtos);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CompanyDto> findLargestCompanies(int page, int size) {
        log.info("Finding largest companies");

        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companyPage = companyRepository.findLargestCompanies(pageable);

        List<CompanyDto> companyDtos = companyMapper.toDtoList(companyPage.getContent());

        return createPagedResponse(companyPage, companyDtos);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IndustryStatsDto> getTopIndustries(int limit) {
        log.info("Getting top {} industries", limit);

        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> results = companyRepository.getTopIndustries(pageable);

        return results.stream()
                .map(result -> IndustryStatsDto.builder()
                        .industry((String) result[0])
                        .companyCount((Long) result[1])
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsDto getCompanyStats() {
        log.info("Getting company statistics");

        Long totalCompanies = companyRepository.getTotalCompanyCount();
        Long companiesWithLinkedin = companyRepository.getCompaniesWithLinkedinCount();
        Long companiesWithWebsite = companyRepository.getCompaniesWithWebsiteCount();
        Long uniqueIndustries = companyRepository.getUniqueIndustryCount();

        return DashboardStatsDto.builder()
                .totalCompanies(totalCompanies)
                .companiesWithLinkedin(companiesWithLinkedin)
                .companiesWithWebsite(companiesWithWebsite)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyDto findByName(String name) {
        log.info("Finding company by name: {}", name);

        Company company = companyRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "name", name));

        return companyMapper.toDto(company);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyDto> findByIds(List<Long> ids) {
        log.info("Finding companies by IDs: {}", ids);

        List<Company> companies = companyRepository.findAllById(ids);
        return companyMapper.toDtoList(companies);
    }

    // Helper methods
    private PagedResponse<CompanyDto> createPagedResponse(Page<Company> companyPage, List<CompanyDto> companyDtos) {
        return PagedResponse.<CompanyDto>builder()
                .content(companyDtos)
                .page(companyPage.getNumber())
                .size(companyPage.getSize())
                .totalElements(companyPage.getTotalElements())
                .totalPages(companyPage.getTotalPages())
                .first(companyPage.isFirst())
                .last(companyPage.isLast())
                .empty(companyPage.isEmpty())
                .numberOfElements(companyPage.getNumberOfElements())
                .build();
    }

    private Specification<Company> buildCompanySpecification(CompanySearchRequest searchRequest) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            // Name filter
            if (searchRequest.getName() != null && !searchRequest.getName().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + searchRequest.getName().toLowerCase() + "%"
                ));
            }

            // Industry filter
            if (searchRequest.getIndustry() != null && !searchRequest.getIndustry().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("industry")),
                        "%" + searchRequest.getIndustry().toLowerCase() + "%"
                ));
            }

            // Domain filter
            if (searchRequest.getDomain() != null && !searchRequest.getDomain().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("domain")),
                        "%" + searchRequest.getDomain().toLowerCase() + "%"
                ));
            }

            // Employee count filters
            if (searchRequest.getMinEmployees() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("employeeCount"), searchRequest.getMinEmployees()
                ));
            }

            if (searchRequest.getMaxEmployees() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("employeeCount"), searchRequest.getMaxEmployees()
                ));
            }

            if (searchRequest.getEmployeeCountRange() != null && !searchRequest.getEmployeeCountRange().trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                        root.get("employeeCountRange"), searchRequest.getEmployeeCountRange()
                ));
            }

            // Contact filters
            if (searchRequest.getHasWebsite() != null) {
                if (searchRequest.getHasWebsite()) {
                    predicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("website")),
                            criteriaBuilder.notEqual(root.get("website"), "")
                    ));
                } else {
                    predicates.add(criteriaBuilder.or(
                            criteriaBuilder.isNull(root.get("website")),
                            criteriaBuilder.equal(root.get("website"), "")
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

            return criteriaBuilder.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }
}