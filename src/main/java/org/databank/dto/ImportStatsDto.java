package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportStatsDto {
    @Builder.Default
    private Long newPeopleCreated = 0L;

    @Builder.Default
    private Long existingPeopleUpdated = 0L;

    @Builder.Default
    private Long newCompaniesCreated = 0L;

    @Builder.Default
    private Long existingCompaniesLinked = 0L;

    @Builder.Default
    private Long newLocationsCreated = 0L;

    @Builder.Default
    private Long existingLocationsLinked = 0L;

    @Builder.Default
    private Long emailsValidated = 0L;

    @Builder.Default
    private Long phonesFormatted = 0L;

    @Builder.Default
    private Long duplicatesFound = 0L;

    @Builder.Default
    private Long enrichmentAttempts = 0L;
}