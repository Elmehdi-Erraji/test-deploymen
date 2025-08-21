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
public class AddToListRequest {
    private List<Long> personIds;
    private List<Long> companyIds;

    public boolean hasPersonIds() {
        return personIds != null && !personIds.isEmpty();
    }

    public boolean hasCompanyIds() {
        return companyIds != null && !companyIds.isEmpty();
    }

    public boolean isEmpty() {
        return !hasPersonIds() && !hasCompanyIds();
    }
}