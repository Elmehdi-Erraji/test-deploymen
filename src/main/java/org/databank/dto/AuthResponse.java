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
public class AuthResponse {
    private String token;
    private String refreshToken;
    @Builder.Default
    private String tokenType = "Bearer";
    private Long expiresIn;
    private UserDto user;
    private LocalDateTime loginTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserDto {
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

        // Computed fields
        private boolean isAdmin;
        private boolean hasExportCredits;
        private boolean hasEnrichmentCredits;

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
    }
}