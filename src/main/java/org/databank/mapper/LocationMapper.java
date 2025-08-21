package org.databank.mapper;

import org.databank.dto.LocationDto;
import org.databank.entity.Location;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LocationMapper {

    public LocationDto toDto(Location location) {
        if (location == null) return null;

        return LocationDto.builder()
                .id(location.getId())
                .city(location.getCity())
                .state(location.getState())
                .country(location.getCountry())
                .postalCode(location.getPostalCode())
                .geojson(location.getGeojson())
                .createdAt(location.getCreatedAt())
                .build();
    }

    public List<LocationDto> toDtoList(List<Location> locations) {
        return locations.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
