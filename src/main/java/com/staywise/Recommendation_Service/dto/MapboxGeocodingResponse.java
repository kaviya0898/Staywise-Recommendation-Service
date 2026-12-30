package com.staywise.Recommendation_Service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Response of Mapbox's /geocoding/v5/mapbox.places/{query}.json
 * Note: Mapbox reports coordinates as [longitude, latitude].
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MapboxGeocodingResponse(
        List<Result> places
) {
    public record Result(
            @JsonProperty("geometry") Geometry geometry,
            @JsonProperty("full_text") String fullText
    ) {}

    public record Geometry(
            List<Double> coordinates // [lng, lat]
    ) {}
}
