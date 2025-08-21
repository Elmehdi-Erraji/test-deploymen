package org.databank.repository;

import org.databank.entity.ListItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ListItemRepository extends JpaRepository<ListItem, Long> {

    /**
     * Find all items in a list
     */
    @Query("SELECT li FROM ListItem li " +
            "LEFT JOIN FETCH li.person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "LEFT JOIN FETCH li.company c " +
            "WHERE li.list.id = :listId " +
            "ORDER BY li.addedAt DESC")
    Page<ListItem> findByListId(@Param("listId") Long listId, Pageable pageable);

    /**
     * Find person items in a list
     */
    @Query("SELECT li FROM ListItem li " +
            "LEFT JOIN FETCH li.person p " +
            "LEFT JOIN FETCH p.company " +
            "LEFT JOIN FETCH p.location " +
            "WHERE li.list.id = :listId AND li.person IS NOT NULL " +
            "ORDER BY li.addedAt DESC")
    Page<ListItem> findPersonItemsByListId(@Param("listId") Long listId, Pageable pageable);

    /**
     * Find company items in a list
     */
    @Query("SELECT li FROM ListItem li " +
            "LEFT JOIN FETCH li.company c " +
            "WHERE li.list.id = :listId AND li.company IS NOT NULL " +
            "ORDER BY li.addedAt DESC")
    Page<ListItem> findCompanyItemsByListId(@Param("listId") Long listId, Pageable pageable);

    /**
     * Check if person is already in list
     */
    @Query("SELECT COUNT(li) > 0 FROM ListItem li WHERE li.list.id = :listId AND li.person.id = :personId")
    boolean existsByListIdAndPersonId(@Param("listId") Long listId, @Param("personId") Long personId);

    /**
     * Check if company is already in list
     */
    @Query("SELECT COUNT(li) > 0 FROM ListItem li WHERE li.list.id = :listId AND li.company.id = :companyId")
    boolean existsByListIdAndCompanyId(@Param("listId") Long listId, @Param("companyId") Long companyId);

    /**
     * Remove person from list
     */
    @Modifying
    @Query("DELETE FROM ListItem li WHERE li.list.id = :listId AND li.person.id = :personId")
    void removePersonFromList(@Param("listId") Long listId, @Param("personId") Long personId);

    /**
     * Remove company from list
     */
    @Modifying
    @Query("DELETE FROM ListItem li WHERE li.list.id = :listId AND li.company.id = :companyId")
    void removeCompanyFromList(@Param("listId") Long listId, @Param("companyId") Long companyId);

    /**
     * Remove all items from list
     */
    @Modifying
    @Query("DELETE FROM ListItem li WHERE li.list.id = :listId")
    void removeAllItemsFromList(@Param("listId") Long listId);

    /**
     * Count items in list
     */
    @Query("SELECT COUNT(li) FROM ListItem li WHERE li.list.id = :listId")
    Long countByListId(@Param("listId") Long listId);

    /**
     * Count person items in list
     */
    @Query("SELECT COUNT(li) FROM ListItem li WHERE li.list.id = :listId AND li.person IS NOT NULL")
    Long countPersonItemsByListId(@Param("listId") Long listId);

    /**
     * Count company items in list
     */
    @Query("SELECT COUNT(li) FROM ListItem li WHERE li.list.id = :listId AND li.company IS NOT NULL")
    Long countCompanyItemsByListId(@Param("listId") Long listId);

    /**
     * Find lists containing a specific person
     */
    @Query("SELECT li.list FROM ListItem li WHERE li.person.id = :personId")
    List<org.databank.entity.List> findListsContainingPerson(@Param("personId") Long personId);

    /**
     * Find lists containing a specific company
     */
    @Query("SELECT li.list FROM ListItem li WHERE li.company.id = :companyId")
    List<org.databank.entity.List> findListsContainingCompany(@Param("companyId") Long companyId);

    /**
     * Get all person IDs from a list
     */
    @Query("SELECT li.person.id FROM ListItem li WHERE li.list.id = :listId AND li.person IS NOT NULL")
    List<Long> findPersonIdsByListId(@Param("listId") Long listId);

    /**
     * Get all company IDs from a list
     */
    @Query("SELECT li.company.id FROM ListItem li WHERE li.list.id = :listId AND li.company IS NOT NULL")
    List<Long> findCompanyIdsByListId(@Param("listId") Long listId);

    /**
     * Find items added by specific user
     */
    @Query("SELECT li FROM ListItem li WHERE li.addedByUser.email = :userEmail ORDER BY li.addedAt DESC")
    Page<ListItem> findByAddedByUserEmail(@Param("userEmail") String userEmail, Pageable pageable);
}