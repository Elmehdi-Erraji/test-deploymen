package org.databank.service;

import org.databank.dto.*;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {

    /**
     * Authenticate user and return JWT tokens
     */
    AuthResponse login(LoginRequest loginRequest);

    /**
     * Refresh JWT token using refresh token
     */
    AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

    /**
     * Get user profile information
     */
    UserProfileDto getUserProfile(String email);

    /**
     * Change user password
     */
    void changePassword(String email, ChangePasswordRequest changePasswordRequest);

    /**
     * Validate JWT token
     */
    boolean validateToken(String token);

    /**
     * Logout user (invalidate tokens)
     */
    void logout(String email);

    /**
     * Check if user exists and is active
     */
    boolean userExists(String email);

    /**
     * Update user last login time
     */
    void updateLastLoginTime(String email);
}