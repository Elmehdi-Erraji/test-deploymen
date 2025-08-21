package org.databank.repository;

import org.databank.entity.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ListRepository extends JpaRepository<List, Long> {

    /**
     * Find lists by user ID
     */
    @Query("SELECT l FROM List l WHERE l.user.id = :userId ORDER BY l.createdAt DESC")
    Page<List> findByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * Find lists by user email
     */
    @Query("SELECT l FROM List l WHERE l.user.email = :userEmail ORDER BY l.createdAt DESC")
    Page<List> findByUserEmail(@Param("userEmail") String userEmail, Pageable pageable);

    /**
     * Find list by ID and user email (for access control)
     */
    @Query("SELECT l FROM List l WHERE l.id = :listId AND l.user.email = :userEmail")
    Optional<List> findByIdAndUserEmail(@Param("listId") Long listId, @Param("userEmail") String userEmail);

    /**
     * Find list by ID and check if user can access (own list or shared)
     */
    @Query("SELECT l FROM List l WHERE l.id = :listId AND " +
            "(l.user.email = :userEmail OR l.isShared = true)")
    Optional<List> findByIdAndAccessibleByUser(@Param("listId") Long listId, @Param("userEmail") String userEmail);

    /**
     * Find shared lists
     */
    @Query("SELECT l FROM List l WHERE l.isShared = true ORDER BY l.createdAt DESC")
    Page<List> findSharedLists(Pageable pageable);

    /**
     * Find lists by name pattern for user
     */
    @Query("SELECT l FROM List l WHERE l.user.email = :userEmail AND " +
            "l.name ILIKE CONCAT('%', :namePattern, '%')")
    Page<List> findByUserEmailAndNameContaining(@Param("userEmail") String userEmail,
                                                @Param("namePattern") String namePattern,
                                                Pageable pageable);

    /**
     * Check if user owns the list
     */
    @Query("SELECT COUNT(l) > 0 FROM List l WHERE l.id = :listId AND l.user.email = :userEmail")
    boolean isListOwnedByUser(@Param("listId") Long listId, @Param("userEmail") String userEmail);

    /**
     * Check if user can access the list (owns or list is shared)
     */
    @Query("SELECT COUNT(l) > 0 FROM List l WHERE l.id = :listId AND " +
            "(l.user.email = :userEmail OR l.isShared = true)")
    boolean canUserAccessList(@Param("listId") Long listId, @Param("userEmail") String userEmail);

    /**
     * Get list statistics for user
     */
    @Query("SELECT COUNT(l) FROM List l WHERE l.user.email = :userEmail")
    Long countListsByUser(@Param("userEmail") String userEmail);

    /**
     * Get total list count
     */
    @Query("SELECT COUNT(l) FROM List l")
    Long getTotalListCount();

    /**
     * Get shared list count
     */
    @Query("SELECT COUNT(l) FROM List l WHERE l.isShared = true")
    Long getSharedListCount();

    /**
     * Find most recent lists for user
     */
    @Query("SELECT l FROM List l WHERE l.user.email = :userEmail " +
            "ORDER BY l.updatedAt DESC")
    Page<List> findRecentListsByUser(@Param("userEmail") String userEmail, Pageable pageable);

    /**
     * Find lists with most items
     */
    @Query("SELECT l FROM List l " +
            "LEFT JOIN l.listItems li " +
            "GROUP BY l.id " +
            "ORDER BY COUNT(li) DESC")
    Page<List> findListsWithMostItems(Pageable pageable);
}