package org.databank.repository;

import org.databank.entity.ImportJob;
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
public interface ImportJobRepository extends JpaRepository<ImportJob, Long> {

    /**
     * Find import job by import ID
     */
    Optional<ImportJob> findByImportId(String importId);

    /**
     * Find import jobs by user ordered by start date
     */
    Page<ImportJob> findByUserOrderByStartedAtDesc(User user, Pageable pageable);

    /**
     * Find all import jobs ordered by start date
     */
    Page<ImportJob> findAllByOrderByStartedAtDesc(Pageable pageable);

    /**
     * Find import jobs by status
     */
    @Query("SELECT ij FROM ImportJob ij WHERE ij.status = :status ORDER BY ij.startedAt DESC")
    List<ImportJob> findByStatus(@Param("status") ImportJob.ImportStatus status);

    /**
     * Find running import jobs
     */
    @Query("SELECT ij FROM ImportJob ij WHERE ij.status = 'PROCESSING' AND ij.startedAt > :since")
    List<ImportJob> findRunningImports(@Param("since") LocalDateTime since);

    /**
     * Find import jobs by user and date range
     */
    @Query("SELECT ij FROM ImportJob ij WHERE ij.user = :user AND ij.startedAt BETWEEN :startDate AND :endDate ORDER BY ij.startedAt DESC")
    Page<ImportJob> findByUserAndDateRange(@Param("user") User user,
                                           @Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate,
                                           Pageable pageable);

    /**
     * Count import jobs by user
     */
    @Query("SELECT COUNT(ij) FROM ImportJob ij WHERE ij.user = :user")
    Long countByUser(@Param("user") User user);

    /**
     * Count successful imports by user
     */
    @Query("SELECT COUNT(ij) FROM ImportJob ij WHERE ij.user = :user AND ij.status = 'COMPLETED'")
    Long countSuccessfulImportsByUser(@Param("user") User user);

    /**
     * Get total records imported by user
     */
    @Query("SELECT COALESCE(SUM(ij.successfulRows), 0) FROM ImportJob ij WHERE ij.user = :user AND ij.status = 'COMPLETED'")
    Long getTotalRecordsImportedByUser(@Param("user") User user);

    /**
     * Get import statistics
     */
    @Query("SELECT COUNT(ij) FROM ImportJob ij")
    Long getTotalImportCount();

    @Query("SELECT COUNT(ij) FROM ImportJob ij WHERE ij.status = 'COMPLETED'")
    Long getSuccessfulImportCount();

    @Query("SELECT COUNT(ij) FROM ImportJob ij WHERE ij.status = 'FAILED'")
    Long getFailedImportCount();

    @Query("SELECT COALESCE(SUM(ij.successfulRows), 0) FROM ImportJob ij WHERE ij.status = 'COMPLETED'")
    Long getTotalRecordsImported();

    /**
     * Find largest imports
     */
    @Query("SELECT ij FROM ImportJob ij WHERE ij.successfulRows IS NOT NULL ORDER BY ij.successfulRows DESC")
    Page<ImportJob> findLargestImports(Pageable pageable);

    /**
     * Find most active users by import count
     */
    @Query("SELECT ij.user, COUNT(ij) as importCount FROM ImportJob ij WHERE ij.status = 'COMPLETED' GROUP BY ij.user ORDER BY importCount DESC")
    Page<Object[]> findMostActiveUsers(Pageable pageable);

    /**
     * Find imports in date range
     */
    @Query("SELECT ij FROM ImportJob ij WHERE ij.startedAt BETWEEN :startDate AND :endDate ORDER BY ij.startedAt DESC")
    Page<ImportJob> findImportsInDateRange(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate,
                                           Pageable pageable);

    /**
     * Delete old completed import jobs
     */
    @Modifying
    @Query("DELETE FROM ImportJob ij WHERE ij.status IN ('COMPLETED', 'FAILED') AND ij.completedAt < :cutoffDate")
    void deleteOldImportJobs(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find import jobs that need cleanup
     */
    @Query("SELECT ij FROM ImportJob ij WHERE ij.status = 'PROCESSING' AND ij.startedAt < :staleDate")
    List<ImportJob> findStaleImports(@Param("staleDate") LocalDateTime staleDate);
}