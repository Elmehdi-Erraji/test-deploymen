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
public class ListDto {
    private Long id;
    private String name;
    private String description;
    private Long userId;
    private String userEmail;
    private Boolean isShared;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long itemCount;
    private Long personCount;
    private Long companyCount;

    public String getDisplayName() {
        return name != null ? name : "Unnamed List";
    }
}