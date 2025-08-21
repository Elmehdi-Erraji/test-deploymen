package org.databank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsvImportRequest {
    @NotBlank(message = "List name is required")
    @Size(max = 255, message = "List name cannot exceed 255 characters")
    private String listName;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @Builder.Default
    private boolean skipDuplicates = true;

    @Builder.Default
    private boolean createMissingCompanies = true;

    @Builder.Default
    private boolean createMissingLocations = true;

    @Builder.Default
    private boolean validateEmails = true;

    @Builder.Default
    private boolean enrichOnImport = false;

    private String duplicateStrategy; // "SKIP", "UPDATE", "CREATE_NEW"

    // File will be handled separately in multipart request
}