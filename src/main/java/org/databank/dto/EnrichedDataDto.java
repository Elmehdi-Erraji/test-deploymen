package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrichedDataDto {
    private List<String> emails;
    private List<String> phones;
    private String linkedinUrl;
    private String twitterUrl;
    private String facebookUrl;
    private String companyWebsite;
    private String jobTitle;
    private String department;
    private Integer experienceYears;
}