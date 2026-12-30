package com.staywise.Recommendation_Service.client;

import com.staywise.Recommendation_Service.config.OsmFeignConfig;
import com.staywise.Recommendation_Service.dto.NominatimResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Feign client for the OpenStreetMap Nominatim geocoding API.
 * Docs: https://nominatim.org/release-docs/latest/api/Search/
 */
@FeignClient(
        name = "nominatim-client",
        url = "${staywise.places.osm.nominatim-url:https://nominatim.openstreetmap.org}",
        configuration = OsmFeignConfig.class
)
public interface NominatimClient {

    @GetMapping("/search")
    List<NominatimResponse> search(
            @RequestParam("q") String query,
            @RequestParam("format") String format,
            @RequestParam("limit") int limit
    );
}
