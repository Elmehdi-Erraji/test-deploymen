package org.databank.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkEnrichmentRequest {
    @NotEmpty(message = "Person IDs cannot be empty")
    private List<Long> personIds;

    @NotNull(message = "Enrichment type is required")
    private String enrichmentType;

    @Builder.Default
    private boolean continueOnError = true;
    private Integer maxCreditsToUse;
}