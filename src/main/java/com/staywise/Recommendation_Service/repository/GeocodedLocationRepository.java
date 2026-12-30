package com.staywise.Recommendation_Service.repository;

import com.staywise.Recommendation_Service.model.GeocodedLocation;
import com.staywise.Recommendation_Service.dto.LocationCoordinates;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface GeocodedLocationRepository extends JpaRepository<GeocodedLocation,Long> {

    List<GeocodedLocation> findBySearchTextContainingIgnoreCase(String searchText);

    Optional<GeocodedLocation> findBySearchText(String s);

    @Query("SELECT g.latitude AS latitude, g.longitude AS longitude " +
            "FROM GeocodedLocation g WHERE g.locationId = :locationId")
    Optional<LocationCoordinates> findCoordinatesByLocationId(Long locationId);
}
