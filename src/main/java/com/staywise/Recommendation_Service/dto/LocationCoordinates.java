package com.staywise.Recommendation_Service.dto;

/**
 * Constructor-based projection for coordinate lookups.
 * Spring Data maps the JPQL result columns (aliases {@code latitude}, {@code longitude})
 * onto the matching record components, so no CGLIB proxy is required.
 */
public record LocationCoordinates(Double latitude, Double longitude) {
}
