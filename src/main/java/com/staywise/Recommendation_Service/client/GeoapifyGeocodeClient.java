package com.staywise.Recommendation_Service.client;

import com.staywise.Recommendation_Service.dto.GeoapifyGeocodeResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Feign client for Geoapify's Geocode API.
 * Docs: https://developers.geoapify.com/reference/geocode
 */
@FeignClient(
        name = "geoapify-geocode-client",
        url = "${staywise.places.geoapify.url:https://api.geoapify.com}"
)
public interface GeoapifyGeocodeClient {

    /**
     * Returns the raw JSON body instead of a typed list: Geoapify's
     * response shape varies (array, wrapped object, string lat/lon in
     * some entries), and strict record deserialization throws
     * feign.codec.DecodeException on any of those variants. The
     * provider parses the raw body defensively.
     */
    @GetMapping("/v1/geocode/search")
    String search(
            @RequestParam("text") String text,
            @RequestParam("apiKey") String apiKey,
            @RequestParam("limit") int limit
    );
}
