package com.staywise.Recommendation_Service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Single entry from Geoapify's /v1/geocode/search endpoint
 * (the response is a JSON array of these).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoapifyGeocodeResult(
        Double lat,
        Double lon,
        String name
) {
}
