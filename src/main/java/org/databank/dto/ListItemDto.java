package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListItemDto {
    private Long id;
    private Long listId;
    private PersonDto person;
    private CompanyDto company;
    private LocalDateTime addedAt;
    private String addedByUserEmail;
    private String itemType; // "PERSON" or "COMPANY"

    public String getItemType() {
        if (person != null) return "PERSON";
        if (company != null) return "COMPANY";
        return "UNKNOWN";
    }
}