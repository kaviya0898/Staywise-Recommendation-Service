package com.staywise.Recommendation_Service.service;

import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
import com.staywise.Recommendation_Service.exceptionHandler.GeocodingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Routes a geocoding request through every registered
 * {@link LocationProvider} in @Order sequence until one succeeds.
 *
 * Spring injects ALL LocationProvider beans as a List, already sorted
 * by their @Order value (lowest first):
 *     [ OsmLocationProvider(1), GoogleMapsLocationProvider(2),
 *       MapboxLocationProvider(3), GeoapifyLocationProvider(4), ... ]
 *
 * Fallback rules (mirrors AmenityProviderRouter in proximity-service):
 *   - provider throws             -> log + move to next
 *   - provider returns null       -> log + move to next
 *   - provider returns a result   -> return it immediately, stop
 *
 * If ALL providers fail, the last exception is rethrown so callers
 * (DestinationService / RecommendationService) see a real failure.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LocationProviderRouter {

    private final List<LocationProvider> providers;

    public GeoCodedLocationdto getLocation(String searchText) {
        if (providers == null || providers.isEmpty()) {
            log.warn("No LocationProvider implementations registered");
            throw new RuntimeException("No LocationProvider available for geocoding");
        }

        RuntimeException lastFailure = null;

        for (LocationProvider provider : providers) {
            String name = provider.getClass().getSimpleName();
            try {
                GeoCodedLocationdto result = provider.getLocation(searchText);

                if (result != null) {
                    log.info("Provider [{}] succeeded for '{}'", name, searchText);
                    return result;
                }

                log.info("Provider [{}] returned NULL — trying next provider", name);
            } catch (Exception e) {
                log.warn("Provider [{}] FAILED for '{}' — trying next provider. Cause: {}",
                        name, searchText, e.getMessage(), e);
                lastFailure = e instanceof RuntimeException re
                        ? re
                        : new RuntimeException("Geocoding provider failure", e);
            }
        }

        log.error("All LocationProviders failed for '{}' — no location found", searchText);
        throw new GeocodingException(searchText, lastFailure);
    }
}
