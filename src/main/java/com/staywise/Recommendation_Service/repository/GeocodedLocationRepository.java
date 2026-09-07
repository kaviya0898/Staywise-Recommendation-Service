package com.staywise.Recommendation_Service.repository;

import com.staywise.Recommendation_Service.model.GeocodedLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GeocodedLocationRepository extends JpaRepository<GeocodedLocation,Long> {

    List<GeocodedLocation> findBySearchTextContainingIgnoreCase(String searchText);
}
