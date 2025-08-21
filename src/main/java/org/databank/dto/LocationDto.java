package org.databank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationDto {
    private Long id;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String geojson;
    private LocalDateTime createdAt;

    // Computed fields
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