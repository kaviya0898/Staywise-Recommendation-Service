package com.staywise.Recommendation_Service.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

/**
 * Feign configuration for the Nominatim client.
 * Nominatim requires a valid User-Agent header, so we set it here
 * instead of on every request.
 */
public class OsmFeignConfig {

    @Value("${staywise.places.osm.user-agent:Staywise-Recommendation-Service/1.0}")
    private String userAgent;

    @Bean
    public RequestInterceptor osmHeaders() {
        return template -> {
            template.header("Accept", "*/*");
            template.header("User-Agent", userAgent);
        };
    }
}
