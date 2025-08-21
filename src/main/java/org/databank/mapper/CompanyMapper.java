package org.databank.mapper;

import lombok.Builder;
import org.databank.dto.CompanyDto;
import org.databank.dto.PersonDto;
import org.databank.entity.Company;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CompanyMapper {

    public CompanyDto toDto(Company company) {
        if (company == null) return null;

        return CompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .displayName(company.getDisplayName())
                .domain(company.getDomain())
                .industry(company.getIndustry())
                .employeeCount(company.getEmployeeCount())
                .employeeCountRange(company.getEmployeeCountRange())
                .employeeCountDisplay(company.getEmployeeCountDisplay())
                .website(company.getWebsite())
                .linkedinUrl(company.getLinkedinUrl())
                .description(company.getDescription())
                .keywords(company.getKeywords())
                .vatNumber(company.getVatNumber())
                .revenue(company.getRevenue())
                .lastBalanceSheetDate(company.getLastBalanceSheetDate())
                .annualRevenue(company.getAnnualRevenue())
                .totalFunding(company.getTotalFunding())
                .latestFunding(company.getLatestFunding())
                .latestFundingAmount(company.getLatestFundingAmount())
                .lastRaisedAt(company.getLastRaisedAt())
                .companyAddress(company.getCompanyAddress())
                .companyEmail(company.getCompanyEmail())
                .companyPhone(company.getCompanyPhone())
                .facebookUrl(company.getFacebookUrl())
                .twitterUrl(company.getTwitterUrl())
                .seoDescription(company.getSeoDescription())
                .technologies(company.getTechnologies())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }

    public List<CompanyDto> toDtoList(List<Company> companies) {
        return companies.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}