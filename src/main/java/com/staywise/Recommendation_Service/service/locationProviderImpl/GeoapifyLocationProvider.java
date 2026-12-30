package com.staywise.Recommendation_Service.service.locationProviderImpl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.staywise.Recommendation_Service.client.GeoapifyGeocodeClient;
import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
import com.staywise.Recommendation_Service.service.LocationProvider;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Geoapify Geocode provider.
 *
 * @Order(4) — the last provider in the router chain.
 * Reads STAYWISE_GEOAPIFY_APIKEY from the environment; if it is not set,
 * the provider logs a warning and throws so the router skips past
 * it instead of crashing the chain.
 *
 * The client returns the raw JSON body (not a typed list) because
 * Geoapify's response shape varies between entries, and the provider
 * parses it defensively — an unexpected shape logs the raw body and
 * is treated as "no results" instead of throwing a decode exception.
 */
@Component
@RequiredArgsConstructor
@Order(2)
@Slf4j
public class GeoapifyLocationProvider implements LocationProvider {

    private final GeoapifyGeocodeClient geoapifyGeocodeClient;
    private final ObjectMapper objectMapper;

    @Value("${STAYWISE_GEOAPIFY_APIKEY}")
    private String apiKey;

    @Override
    public GeoCodedLocationdto getLocation(String searchText) {

        if (apiKey == null || apiKey.isBlank()) {
            log.warn("GEOAPIFY_API_KEY not set — skipping Geoapify geocoding");
            throw new RuntimeException("Geoapify: API key not configured");
        }

        log.info("Geoapify geocoding request for: {}", searchText);

        String rawBody;
        try {
            rawBody = geoapifyGeocodeClient.search(searchText, apiKey, 1);
        } catch (FeignException e) {
            log.error("Geoapify API call failed for '{}': HTTP status={}, body={}",
                    searchText, e.status(), e.contentUTF8(), e);
            throw new RuntimeException("Geoapify geocoding failed: " + e.status(), e);
        } catch (Exception e) {
            log.error("Geoapify geocoding error for '{}': {}", searchText, e.getMessage(), e);
            throw new RuntimeException("Geoapify geocoding failed", e);
        }

        if (rawBody == null || rawBody.isBlank()) {
            log.warn("Geoapify returned an empty body for: {}", searchText);
            throw new RuntimeException("Geoapify: location not found: " + searchText);
        }

        JsonNode root;
        try {
            root = objectMapper.readTree(rawBody);
        } catch (Exception e) {
            log.error("Geoapify returned unparseable JSON for '{}': body={}",
                    searchText, rawBody, e);
            throw new RuntimeException("Geoapify: unparseable response", e);
        }

        // Geoapify normally returns a JSON array of result objects.
        // Find the first entry with valid lat/lon (numbers or numeric strings).
        JsonNode results = root.isArray() ? root : root.path("results");
        if (results == null || !results.isArray() || results.isEmpty()) {
            log.warn("Geoapify returned no results for: {} (body={})", searchText, rawBody);
            throw new RuntimeException("Geoapify: location not found: " + searchText);
        }

        for (JsonNode item : results) {
            if (item == null || !item.has("lat") || !item.has("lon")) {
                continue;
            }
            double latitude = item.get("lat").asDouble(Double.NaN);
            double longitude = item.get("lon").asDouble(Double.NaN);
            if (Double.isNaN(latitude) || Double.isNaN(longitude)
                    || !Double.isFinite(latitude) || !Double.isFinite(longitude)) {
                log.warn("Geoapify result has unusable coordinates, skipping: {}", item);
                continue;
            }

            log.info("Geoapify geocoded '{}' -> lat={}, lon={}", searchText, latitude, longitude);
            return new GeoCodedLocationdto(latitude, longitude);
        }

        log.warn("Geoapify returned results but none with valid coordinates for: {}", searchText);
        throw new RuntimeException("Geoapify: no usable coordinates found: " + searchText);
    }
}
