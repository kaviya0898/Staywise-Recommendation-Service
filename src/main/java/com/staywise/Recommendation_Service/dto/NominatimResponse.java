package com.staywise.Recommendation_Service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Single entry from the Nominatim /search endpoint (format=jsonv2).
 * Nominatim returns lat/lon as strings; extra fields are ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NominatimResponse(
        String place_id,
        String lat,
        String lon,
        String display_name,
        String type
) {
}
