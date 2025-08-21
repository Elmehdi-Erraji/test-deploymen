package org.databank.repository;

import org.databank.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email for authentication
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by email and active status
     */
    Optional<User> findByEmailAndIsActive(String email, Boolean isActive);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find all active users
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true")
    Page<User> findActiveUsers(Pageable pageable);

    /**
     * Find users by role
     */
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.isActive = true")
    Page<User> findByRole(@Param("role") User.UserRole role, Pageable pageable);

    /**
     * Find users with low export credits
     */
    @Query("SELECT u FROM User u WHERE u.exportLimit <= :threshold AND u.isActive = true")
    List<User> findUsersWithLowExportLimit(@Param("threshold") Integer threshold);

    /**
     * Find users with low enrichment credits
     */
    @Query("SELECT u FROM User u WHERE u.enrichmentCredits <= :threshold AND u.isActive = true")
    List<User> findUsersWithLowEnrichmentCredits(@Param("threshold") Integer threshold);

    /**
     * Update last login time
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime WHERE u.id = :userId")
    void updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);

    /**
     * Update export limit
     */
    @Modifying
    @Query("UPDATE User u SET u.exportLimit = :newLimit WHERE u.id = :userId")
    void updateExportLimit(@Param("userId") Long userId, @Param("newLimit") Integer newLimit);

    /**
     * Update enrichment credits
     */
    @Modifying
    @Query("UPDATE User u SET u.enrichmentCredits = :newCredits WHERE u.id = :userId")
    void updateEnrichmentCredits(@Param("userId") Long userId, @Param("newCredits") Integer newCredits);

    /**
     * Deduct export credits
     */
    @Modifying
    @Query("UPDATE User u SET u.exportLimit = u.exportLimit - :amount WHERE u.id = :userId AND u.exportLimit >= :amount")
    int deductExportCredits(@Param("userId") Long userId, @Param("amount") Integer amount);

    /**
     * Deduct enrichment credits
     */
    @Modifying
    @Query("UPDATE User u SET u.enrichmentCredits = u.enrichmentCredits - :amount WHERE u.id = :userId AND u.enrichmentCredits >= :amount")
    int deductEnrichmentCredits(@Param("userId") Long userId, @Param("amount") Integer amount);

    /**
     * Deactivate user
     */
    @Modifying
    @Query("UPDATE User u SET u.isActive = false WHERE u.id = :userId")
    void deactivateUser(@Param("userId") Long userId);

    /**
     * Get user statistics
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true")
    Long getActiveUserCount();

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.isActive = true")
    Long getUserCountByRole(@Param("role") User.UserRole role);

    @Query("SELECT COUNT(u) FROM User u WHERE u.lastLoginAt >= :since")
    Long getActiveUsersSince(@Param("since") LocalDateTime since);
}