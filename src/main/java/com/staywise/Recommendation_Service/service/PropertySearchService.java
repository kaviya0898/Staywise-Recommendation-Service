package com.staywise.Recommendation_Service.service;

import com.staywise.Recommendation_Service.apiResponse.ApiResponse;
import com.staywise.Recommendation_Service.client.PropertyServiceClient;
import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
import com.staywise.Recommendation_Service.dto.PropertySearchRequestDto;
import com.staywise.Recommendation_Service.dto.LocationCoordinates;
import com.staywise.Recommendation_Service.repository.GeocodedLocationRepository;
import com.staywise.common.dto.dto.PropertyInternalSearchRequestDto;
import com.staywise.common.dto.dto.PropertySearchPageResponseDto;
import com.staywise.common.dto.dto.PropertySearchResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertySearchService {


    private final PropertyServiceClient propertyServiceClient;
    private final GeocodedLocationRepository geocodedLocationRepository;
    private final DestinationService destinationService;

    public PropertySearchPageResponseDto searchProperties(PropertySearchRequestDto request) {

        Double latitude;
        Double longitude;

        log.info("Searching properties through Property-Service with destination: {}", request.destination());

        if (request.locationId() != null) {
            log.info("Using provided locationId: {}", request.locationId());
            LocationCoordinates coordinates = geocodedLocationRepository.findCoordinatesByLocationId(request.locationId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
            latitude = coordinates.latitude();
            longitude = coordinates.longitude();
            log.info("Resolved coordinates from locationId {}: latitude={}, longitude={}",
                    request.locationId(), latitude, longitude);
        } else {
            log.info("No locationId provided, geocoding destination: {}", request.destination());
            GeoCodedLocationdto geoCodedLocationdto = destinationService.geocodeDestination(request.destination())
                    .orElseThrow(() -> new RuntimeException("Destination not found"));
            latitude = geoCodedLocationdto.latitude();
            longitude = geoCodedLocationdto.longitude();
            log.info("Resolved coordinates from destination '{}': latitude={}, longitude={}",
                    request.destination(), latitude, longitude);
        }

        log.info("Final search parameters -> locationId: {}, latitude: {}, longitude: {}",
                request.locationId(), latitude, longitude);

        PropertyInternalSearchRequestDto internalRequest = new PropertyInternalSearchRequestDto(
                latitude,
                longitude,
               request.listingType(),
                request.maxDistanceKm(),
                request.page(),
                request.size()

        );

        log.info("Internal request sent to Property-Service -> {}",
                internalRequest);
        log.info("Internal request details -> latitude: {}, longitude: {}, listingType: {}, maxDistanceKm: {}",
                latitude, longitude, request.listingType(), request.maxDistanceKm());

        var apiResponse = propertyServiceClient.searchProperties(internalRequest);
        log.info("Raw API response: {}", apiResponse);

        PropertySearchPageResponseDto properties = apiResponse.getData();

        log.info("Received {} properties from Property-Service",
                properties != null ? properties.content().size() : 0);

        return properties;
    }

}
