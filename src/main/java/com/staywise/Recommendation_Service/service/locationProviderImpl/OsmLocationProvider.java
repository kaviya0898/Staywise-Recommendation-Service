//package com.staywise.Recommendation_Service.service.locationProviderImpl;
//
//import com.staywise.Recommendation_Service.client.NominatimClient;
//import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
//import com.staywise.Recommendation_Service.dto.NominatimResponse;
//import com.staywise.Recommendation_Service.service.LocationProvider;
//import feign.FeignException;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.core.annotation.Order;
//import org.springframework.stereotype.Component;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
///**
// * OpenStreetMap (Nominatim) geocoding provider.
// *
// * Registered with @Order(1) so the router tries it FIRST.
// * If it fails (API error, or no match found) it throws a
// * RuntimeException — the router catches that and falls back
// * to the next provider (Google Maps, @Order(2)).
// *
// * Nominatim's usage policy allows ~1 request/second, so calls are
// * throttled to a minimum 1.1s gap — this matters because
// * RecommendationService geocodes a whole batch of addresses in a loop.
// */
//@Component
//@RequiredArgsConstructor
//@Order(1)
//@Slf4j
//public class OsmLocationProvider implements LocationProvider {
//
//    private final NominatimClient nominatimClient;
//
//    private static final long MIN_CALL_INTERVAL_MS = 1_100L;
//
//    private final Object throttleLock = new Object();
//    private long lastCallAtNanos = 0L;
//
//    @Override
//    public GeoCodedLocationdto getLocation(String searchText) {
//
//        log.info("OSM geocoding request for: {}", searchText);
//
//        // Nominatim handles full house-number-level addresses poorly, so
//        // if the full query returns nothing, retry with progressively
//        // reduced components (drop house number, then street, then suburb).
//        for (String query : candidateQueries(searchText)) {
//            throttle();
//
//            List<NominatimResponse> results;
//            try {
//                results = nominatimClient.search(query, "jsonv2", 1);
//            } catch (FeignException e) {
//                // Log the actual HTTP status + body so we can tell a 429
//                // (rate limit), 403 (User-Agent rejection) apart from a timeout.
//                log.error("Nominatim API call failed for '{}': HTTP status={}, body={}",
//                        query, e.status(), e.contentUTF8(), e);
//                throw new RuntimeException("OSM geocoding failed: " + e.status(), e);
//            } catch (Exception e) {
//                log.error("Nominatim geocoding error for '{}': {}", query, e.getMessage(), e);
//                throw new RuntimeException("OSM geocoding failed", e);
//            }
//
//            if (results == null || results.isEmpty()) {
//                log.info("OSM returned no results for '{}', trying reduced query", query);
//                continue;
//            }
//
//            NominatimResponse first = results.get(0);
//
//            double latitude;
//            double longitude;
//            try {
//                latitude = Double.parseDouble(first.lat());
//                longitude = Double.parseDouble(first.lon());
//            } catch (NumberFormatException e) {
//                log.error("OSM returned unparseable coordinates for: {}", query, e);
//                continue;
//            }
//
//            if (!query.equals(searchText)) {
//                log.info("OSM matched on reduced query '{}' (original: '{}')", query, searchText);
//            }
//            log.info("OSM geocoded '{}' -> lat={}, lon={}", searchText, latitude, longitude);
//            return new GeoCodedLocationdto(latitude, longitude);
//        }
//
//        log.warn("OSM returned no results for any candidate query of: {}", searchText);
//        throw new RuntimeException("OSM: location not found: " + searchText);
//    }
//
//    /**
//     * Full address first, then drop components from the front
//     * (house number, street, ...) keeping at least the last 2 parts,
//     * since town + state/zip are the most reliable Nominatim matchers.
//     */
//    private List<String> candidateQueries(String address) {
//        List<String> parts = Arrays.stream(address.split(","))
//                .map(String::trim)
//                .filter(p -> !p.isEmpty())
//                .toList();
//
//        List<String> queries = new ArrayList<>();
//        queries.add(address);
//        for (int drop = 1; drop < Math.max(0, parts.size() - 2); drop++) {
//            String reduced = String.join(", ", parts.subList(drop, parts.size()));
//            if (!queries.contains(reduced)) {
//                queries.add(reduced);
//            }
//        }
//        return queries;
//    }
//
//        double latitude;
//        double longitude;
//        try {
//            latitude = Double.parseDouble(first.lat());
//            longitude = Double.parseDouble(first.lon());
//        } catch (NumberFormatException e) {
//            log.error("OSM returned unparseable coordinates for: {}", searchText, e);
//            throw new RuntimeException("OSM: invalid coordinates", e);
//        }
//
//        log.info("OSM geocoded '{}' -> lat={}, lon={}", searchText, latitude, longitude);
//
//        return new GeoCodedLocationdto(latitude, longitude);
//    }
//
//    /**
//     * Enforce a minimum 1.1s gap between Nominatim calls (their usage
//     * policy is 1 request/second). Threads waiting on a batch of addresses
//     * simply sleep until the window opens.
//     */
//    private void throttle() {
//        long minIntervalNanos = MIN_CALL_INTERVAL_MS * 1_000_000L;
//        synchronized (throttleLock) {
//            long now = System.nanoTime();
//            long sinceLast = now - lastCallAtNanos;
//            if (sinceLast < minIntervalNanos) {
//                long waitMs = (minIntervalNanos - sinceLast) / 1_000_000L;
//                log.debug("Nominatim throttle: sleeping {}ms to respect 1 req/s policy", waitMs);
//                try {
//                    Thread.sleep(waitMs);
//                } catch (InterruptedException ie) {
//                    Thread.currentThread().interrupt();
//                }
//            }
//            lastCallAtNanos = System.nanoTime();
//        }
//    }
//}
