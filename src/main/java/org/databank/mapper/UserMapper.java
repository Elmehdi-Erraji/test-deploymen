package org.databank.mapper;

import org.databank.dto.UserProfileDto;
import org.databank.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserProfileDto toProfileDto(User user) {
        if (user == null) return null;

        return UserProfileDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .exportLimit(user.getExportLimit())
                .enrichmentCredits(user.getEnrichmentCredits())
                .isActive(user.getIsActive())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public org.databank.dto.AuthResponse.UserDto toAuthUserDto(User user) {
        if (user == null) return null;

        return org.databank.dto.AuthResponse.UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .exportLimit(user.getExportLimit())
                .enrichmentCredits(user.getEnrichmentCredits())
                .isActive(user.getIsActive())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .build();
    }
}