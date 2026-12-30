package com.staywise.Recommendation_Service.repository;

import com.staywise.Recommendation_Service.dto.LocationCoordinates;
import com.staywise.Recommendation_Service.model.HashedGeocode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface HashedGeocodeRepository extends JpaRepository<HashedGeocode, Long> {

    @Query("""
    SELECT
     h.id AS addressHashId,
     h.addressHash AS addressHash,
     h.latitude AS latitude,
     h.longitude AS longitude
    FROM HashedGeocode h
    WHERE h.addressHash IN :addressHashes
""")
    List<GeocodeProjection> findCoordinatesByAddressHashes(
            @Param("addressHashes") Collection<String> addressHashes
    );
}
