package org.databank.repository;

import org.databank.entity.Location;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    /**
     * Find location by exact match of city, state, country
     */
    @Query("SELECT l FROM Location l WHERE " +
            "(:city IS NULL OR l.city ILIKE :city) AND " +
            "(:state IS NULL OR l.state ILIKE :state) AND " +
            "l.country ILIKE :country")
    Optional<Location> findByExactLocation(@Param("city") String city,
                                           @Param("state") String state,
                                           @Param("country") String country);

    /**
     * Find locations by country
     */
    @Query("SELECT l FROM Location l WHERE l.country ILIKE :country")
    Page<Location> findByCountry(@Param("country") String country, Pageable pageable);

    /**
     * Find locations by city (case-insensitive)
     */
    @Query("SELECT l FROM Location l WHERE l.city ILIKE CONCAT('%', :city, '%')")
    Page<Location> findByCityContaining(@Param("city") String city, Pageable pageable);

    /**
     * Find locations by state
     */
    @Query("SELECT l FROM Location l WHERE l.state ILIKE CONCAT('%', :state, '%')")
    Page<Location> findByStateContaining(@Param("state") String state, Pageable pageable);

    /**
     * Get all unique countries
     */
    @Query("SELECT DISTINCT l.country FROM Location l WHERE l.country IS NOT NULL ORDER BY l.country")
    List<String> findAllCountries();

    /**
     * Get all unique states for a country
     */
    @Query("SELECT DISTINCT l.state FROM Location l WHERE l.country ILIKE :country AND l.state IS NOT NULL ORDER BY l.state")
    List<String> findStatesByCountry(@Param("country") String country);

    /**
     * Get all unique cities for a state and country
     */
    @Query("SELECT DISTINCT l.city FROM Location l WHERE " +
            "l.country ILIKE :country AND " +
            "(:state IS NULL OR l.state ILIKE :state) AND " +
            "l.city IS NOT NULL ORDER BY l.city")
    List<String> findCitiesByStateAndCountry(@Param("country") String country, @Param("state") String state);

    /**
     * Search locations by partial match
     */
    @Query("SELECT l FROM Location l WHERE " +
            "(:searchTerm IS NULL OR " +
            "l.city ILIKE CONCAT('%', :searchTerm, '%') OR " +
            "l.state ILIKE CONCAT('%', :searchTerm, '%') OR " +
            "l.country ILIKE CONCAT('%', :searchTerm, '%'))")
    Page<Location> searchLocations(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Get location statistics
     */
    @Query("SELECT COUNT(l) FROM Location l")
    Long getTotalLocationCount();

    @Query("SELECT COUNT(DISTINCT l.country) FROM Location l WHERE l.country IS NOT NULL")
    Long getUniqueCountryCount();

    @Query("SELECT COUNT(DISTINCT l.state) FROM Location l WHERE l.state IS NOT NULL")
    Long getUniqueStateCount();

    @Query("SELECT COUNT(DISTINCT l.city) FROM Location l WHERE l.city IS NOT NULL")
    Long getUniqueCityCount();

    /**
     * Get top countries by location count
     */
    @Query("SELECT l.country, COUNT(l) FROM Location l " +
            "WHERE l.country IS NOT NULL " +
            "GROUP BY l.country " +
            "ORDER BY COUNT(l) DESC")
    List<Object[]> getTopCountries(Pageable pageable);

    /**
     * Get top cities by location count
     */
    @Query("SELECT l.city, l.country, COUNT(l) FROM Location l " +
            "WHERE l.city IS NOT NULL " +
            "GROUP BY l.city, l.country " +
            "ORDER BY COUNT(l) DESC")
    List<Object[]> getTopCities(Pageable pageable);
}