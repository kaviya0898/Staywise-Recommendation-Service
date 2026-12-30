package com.staywise.Recommendation_Service.service;

import com.staywise.Recommendation_Service.dto.DestinationDto;
import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
import com.staywise.Recommendation_Service.model.GeocodedLocation;
import com.staywise.Recommendation_Service.repository.GeocodedLocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DestinationService {

    private final GeocodedLocationRepository geocodedLocationRepository;
    // Inject the router — it tries OSM first and falls back to Google Maps on error
    private final LocationProviderRouter locationProviderRouter;

    /**
     * Looks up existing destinations in the database using a case-insensitive,
     * partial match against the {@code search_text} column.
     *
     * <p>Typing "beng" returns every stored destination whose {@code search_text}
     * contains "beng", e.g. "Whitefield, Bengaluru" and "Bommanahalli, Bengaluru".
     * It does not require the match to be at the start of the text.
     *
     * @param destination the (possibly partial) destination text to search for
     * @return list of matching {@link DestinationDto}s, empty if none found
     */
    @Transactional(readOnly = true)
    public List<DestinationDto> findExistingDestination(String destination) {
        if (destination == null || destination.isBlank()) {
            log.warn("Destination is null or blank");
            return List.of();
        }

        log.info("Looking up existing destinations matching '{}'", destination);

        List<DestinationDto> matches = geocodedLocationRepository.findBySearchTextContainingIgnoreCase(destination)
                .stream()
                .map(location -> new DestinationDto(location.getLocationId(), location.getSearchText()))
                .toList();

        log.info("Found {} destination(s) matching '{}'", matches.size(), destination);

        return matches;
    }

    /**
     * Performs geocoding via Google Maps for a destination.
     * Saves the new geocoded location to the DB and returns latitude and longitude.
     *
     * @param searchText the destination name to geocode
     * @return Optional containing GeoCodedLocationdto (latitude, longitude), or empty if geocoding failed
     */
    @Transactional
    public Optional<GeoCodedLocationdto> geocodeDestination(String searchText) {
        if (searchText == null || searchText.isBlank()) {
            log.warn("Search text is null or blank, cannot geocode");
            return Optional.empty();
        }

        log.info("Geocoding location '{}' (OSM first, Google Maps fallback).", searchText);

        try {
            GeoCodedLocationdto geoResult = locationProviderRouter.getLocation(searchText);

            if (geoResult == null) {
                log.info("Google Maps returned no results for '{}'", searchText);
                return Optional.empty();
            }

            GeocodedLocation newLocation = new GeocodedLocation();
            newLocation.setSearchText(searchText);
            newLocation.setLatitude(geoResult.latitude());
            newLocation.setLongitude(geoResult.longitude());
            newLocation.setCreatedAt(LocalDateTime.now());
            newLocation.setUpdatedAt(LocalDateTime.now());

            GeocodedLocation savedLocation = geocodedLocationRepository.save(newLocation);
            log.info("New location '{}' saved to DB with ID: {}", searchText, savedLocation.getLocationId());

            return Optional.of(geoResult);

        } catch (RuntimeException e) {
            log.error("Failed to geocode location '{}': {}", searchText, e.getMessage());
            return Optional.empty();
        }
    }


}
