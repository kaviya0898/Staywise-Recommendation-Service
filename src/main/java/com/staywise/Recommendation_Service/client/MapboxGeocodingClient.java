package com.staywise.Recommendation_Service.client;

import com.staywise.Recommendation_Service.dto.MapboxGeocodingResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign client for Mapbox's Forward Geocoding API.
 * Docs: https://docs.mapbox.com/api/search/geocoding/
 */
@FeignClient(
        name = "mapbox-geocoding-client",
        url = "${staywise.places.mapbox.url:https://api.mapbox.com}"
)
public interface MapboxGeocodingClient {

    @GetMapping("/geocoding/v5/mapbox.places/{query}.json")
    MapboxGeocodingResponse search(
            @PathVariable("query") String query,
            @RequestParam("access_token") String accessToken,
            @RequestParam("limit") int limit
    );
}
