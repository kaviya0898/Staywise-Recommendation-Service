package com.staywise.Recommendation_Service.service.locationProviderImpl;

import com.staywise.Recommendation_Service.client.MapboxGeocodingClient;
import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
import com.staywise.Recommendation_Service.dto.MapboxGeocodingResponse;
import com.staywise.Recommendation_Service.service.LocationProvider;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Mapbox Forward Geocoding provider.
 *
 * @Order(3) — used after OSM(1) and Google(2) in the router chain.
 * Reads MAPBOX_API_KEY from the environment; if it is not set,
 * the provider logs a warning and throws so the router simply
 * skips to the next provider instead of crashing the chain.
 */
@Component
@RequiredArgsConstructor
@Order(3)
@Slf4j
public class MapboxLocationProvider implements LocationProvider {

    private final MapboxGeocodingClient mapboxGeocodingClient;

    @Value("${STAYWISE_MAPBOX_APIKEY}")
    private String apiKey;

    @Override
    public GeoCodedLocationdto getLocation(String searchText) {

        if (apiKey == null || apiKey.isBlank()) {
            log.warn("MAPBOX_API_KEY not set — skipping Mapbox geocoding");
            throw new RuntimeException("Mapbox: API key not configured");
        }

        log.info("Mapbox geocoding request for: {}", searchText);

        MapboxGeocodingResponse response;
        try {
            response = mapboxGeocodingClient.search(searchText, apiKey, 1);
        } catch (FeignException e) {
            log.error("Mapbox API call failed for '{}': HTTP status={}, body={}",
                    searchText, e.status(), e.contentUTF8(), e);
            throw new RuntimeException("Mapbox geocoding failed: " + e.status(), e);
        } catch (Exception e) {
            log.error("Mapbox geocoding error for '{}': {}", searchText, e.getMessage(), e);
            throw new RuntimeException("Mapbox geocoding failed", e);
        }

        if (response == null || response.places() == null || response.places().isEmpty()) {
            log.warn("Mapbox returned no results for: {}", searchText);
            throw new RuntimeException("Mapbox: location not found: " + searchText);
        }

        MapboxGeocodingResponse.Result first = response.places().get(0);
        if (first.geometry() == null || first.geometry().coordinates() == null
                || first.geometry().coordinates().size() < 2) {
            log.error("Mapbox returned malformed geometry for: {}", searchText);
            throw new RuntimeException("Mapbox: invalid coordinates");
        }

        // Mapbox reports coordinates as [longitude, latitude]
        double longitude = first.geometry().coordinates().get(0);
        double latitude = first.geometry().coordinates().get(1);

        log.info("Mapbox geocoded '{}' -> lat={}, lon={}", searchText, latitude, longitude);
        return new GeoCodedLocationdto(latitude, longitude);
    }
}
