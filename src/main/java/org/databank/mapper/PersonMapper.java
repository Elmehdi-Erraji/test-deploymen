package org.databank.mapper;

import org.databank.dto.PersonDto;
import org.databank.entity.Person;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PersonMapper {

    private final CompanyMapper companyMapper;
    private final LocationMapper locationMapper;

    public PersonMapper(CompanyMapper companyMapper, LocationMapper locationMapper) {
        this.companyMapper = companyMapper;
        this.locationMapper = locationMapper;
    }

    public PersonDto toDto(Person person) {
        if (person == null) return null;

        return PersonDto.builder()
                .id(person.getId())
                .firstName(person.getFirstName())
                .lastName(person.getLastName())
                .fullName(person.getFullName())
                .title(person.getTitle())
                .functions(person.getFunctions())
                .seniority(person.getSeniority())
                .seniorityDisplay(person.getSeniorityDisplay())
                .company(person.getCompany() != null ? companyMapper.toDto(person.getCompany()) : null)
                .location(person.getLocation() != null ? locationMapper.toDto(person.getLocation()) : null)
                .primaryEmail(person.getPrimaryEmail())
                .emailConfidence(person.getEmailConfidence())
                .primaryPhone(person.getPrimaryPhone())
                .linkedinUrl(person.getLinkedinUrl())
                .linkedinConnections(person.getLinkedinConnections())
                .jobStartDate(person.getJobStartDate())
                .isEnriched(person.getIsEnriched())
                .dataQualityScore(person.getDataQualityScore())
                .keywords(person.getKeywords())
                .departments(person.getDepartments())
                .emailStatus(person.getEmailStatus())
                .mobilePhone(person.getMobilePhone())
                .corporatePhone(person.getCorporatePhone())
                .createdAt(person.getCreatedAt())
                .updatedAt(person.getUpdatedAt())
                .hasValidEmail(person.hasValidEmail())
                .hasValidPhone(person.hasValidPhone())
                .isHighQuality(person.isHighQuality())
                .build();
    }

    public List<PersonDto> toDtoList(List<Person> people) {
        return people.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}