package com.staywise.Recommendation_Service.service.locationProviderImpl;

import com.google.maps.GeoApiContext;
import com.google.maps.GeocodingApi;
import com.google.maps.errors.ApiException;
import com.google.maps.model.GeocodingResult;
import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
import com.staywise.Recommendation_Service.service.LocationProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Order(1)
@Slf4j
public class GoogleMapsLocationProvider implements LocationProvider {

    private final GeoApiContext geoApiContext;

    @Override
    public GeoCodedLocationdto getLocation(String searchText) {

        log.info("Geocoding request received for location: {}", searchText);

        try {
            GeocodingResult[] results = GeocodingApi
                            .geocode(geoApiContext, searchText)
                            .await();

            if (results.length == 0) {
                log.warn("No coordinates found for location: {}", searchText);
                throw new RuntimeException("Location not found");
            }

            double latitude =
                    results[0].geometry.location.lat;

            double longitude =
                    results[0].geometry.location.lng;

            log.info(
                    "Successfully fetched coordinates for location: {} -> Latitude: {}, Longitude: {}",
                    searchText,
                    latitude,
                    longitude
            );

            return new GeoCodedLocationdto(latitude, longitude);

        } catch (ApiException e) {

            log.error(
                    "Google Geocoding API error for location: {}",
                    searchText,
                    e
            );

            throw new RuntimeException(
                    "Error while geocoding location",
                    e
            );

        } catch (InterruptedException e) {

            log.error(
                    "Thread interrupted while geocoding location: {}",
                    searchText,
                    e
            );

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Error while geocoding location",
                    e
            );

        } catch ( IOException e) {

            log.error(
                    "IO error while geocoding location: {}",
                    searchText,
                    e
            );

            throw new RuntimeException(
                    "Error while geocoding location",
                    e
            );
        }
    }
}