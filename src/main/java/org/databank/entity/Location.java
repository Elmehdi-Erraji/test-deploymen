package org.databank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "locations", indexes = {
        @Index(name = "idx_locations_country", columnList = "country"),
        @Index(name = "idx_locations_city", columnList = "city"),
        @Index(name = "idx_locations_state", columnList = "state")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "city", columnDefinition = "TEXT")
    private String city;

    @Column(name = "state", columnDefinition = "TEXT")
    private String state;

    @Column(name = "country", nullable = false, columnDefinition = "TEXT")
    private String country;

    @Column(name = "postal_code", length = 20, columnDefinition = "TEXT")
    private String postalCode;

    @Column(name = "geojson", columnDefinition = "TEXT")
    private String geojson;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public String getDisplayName() {
        StringBuilder display = new StringBuilder();

        if (city != null && !city.trim().isEmpty()) {
            display.append(city);
        }

        if (state != null && !state.trim().isEmpty()) {
            if (display.length() > 0) {
                display.append(", ");
            }
            display.append(state);
        }

        if (country != null && !country.trim().isEmpty()) {
            if (display.length() > 0) {
                display.append(", ");
            }
            display.append(country);
        }

        return display.length() > 0 ? display.toString() : "Unknown Location";
    }

    public String getShortDisplay() {
        if (city != null && !city.trim().isEmpty()) {
            return city + (country != null ? ", " + country : "");
        }
        return country != null ? country : "Unknown";
    }
}