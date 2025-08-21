package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.databank.entity.User;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private User.UserRole role;
    private String roleDisplay;
    private Integer exportLimit;
    private Integer enrichmentCredits;
    private Boolean isActive;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Usage statistics
    private Long totalSearches;
    private Long totalExports;
    private Long totalEnrichments;
    private LocalDateTime lastActivityAt;

    // Computed fields
    private boolean isAdmin;
    private boolean hasExportCredits;
    private boolean hasEnrichmentCredits;
    private String accountStatus;

    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return firstName != null ? firstName : lastName;
    }

    public String getRoleDisplay() {
        return role != null ? role.name() : "USER";
    }

    public boolean isAdmin() {
        return User.UserRole.ADMIN.equals(role);
    }

    public boolean hasExportCredits() {
        return isAdmin() || (exportLimit != null && exportLimit > 0);
    }

    public boolean hasEnrichmentCredits() {
        return isAdmin() || (enrichmentCredits != null && enrichmentCredits > 0);
    }

    public String getAccountStatus() {
        if (!isActive) return "INACTIVE";
        if (!hasExportCredits() && !hasEnrichmentCredits()) return "LIMITED";
        return "ACTIVE";
    }
}