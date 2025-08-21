package org.databank.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.databank.dto.DashboardStatsDto;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@Transactional(readOnly = true)
public class DashboardRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Cacheable(value = "dashboard-stats", unless = "#result == null")
    public DashboardStatsDto getDashboardStats() {
        String sql = "SELECT * FROM dashboard_statistics";

        Query query = entityManager.createNativeQuery(sql);
        List<Object[]> results = query.getResultList();
        Map<String, Long> statsMap = new HashMap<>();

        for (Object[] row : results) {
            String statName = (String) row[1];  // stat_name column
            Long statValue = ((Number) row[2]).longValue();  // stat_value column
            statsMap.put(statName, statValue);
        }

        return DashboardStatsDto.builder()
                .totalPeople(statsMap.getOrDefault("total_people", 0L))
                .totalCompanies(statsMap.getOrDefault("total_companies", 0L))
                .totalLocations(statsMap.getOrDefault("total_locations", 0L))
                .enrichedPeople(statsMap.getOrDefault("enriched_people", 0L))
                .peopleWithEmail(statsMap.getOrDefault("people_with_email", 0L))
                .peopleWithPhone(statsMap.getOrDefault("people_with_phone", 0L))
                .companiesWithWebsite(statsMap.getOrDefault("companies_with_website", 0L))
                .companiesWithLinkedin(statsMap.getOrDefault("companies_with_linkedin", 0L))
                .activeUsers(statsMap.getOrDefault("active_users", 0L))
                .adminUsers(statsMap.getOrDefault("admin_users", 0L))
                .totalExports(statsMap.getOrDefault("total_exports", 0L))
                .totalEnrichments(statsMap.getOrDefault("total_enrichments", 0L))
                .lastUpdated(LocalDateTime.now())
                .build();
    }
}