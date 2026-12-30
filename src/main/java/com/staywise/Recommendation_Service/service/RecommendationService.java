package com.staywise.Recommendation_Service.service;

import com.staywise.Recommendation_Service.client.ProximityClient;
import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
import com.staywise.Recommendation_Service.dto.RecommendationRequestDto;
import com.staywise.Recommendation_Service.model.HashedGeocode;
import com.staywise.Recommendation_Service.repository.GeocodeProjection;
import com.staywise.Recommendation_Service.repository.HashedGeocodeRepository;
import com.staywise.Recommendation_Service.util.AddressHashUtil;
import com.staywise.common.dto.dto.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final LocationProviderRouter locationProviderRouter;
    private final HashedGeocodeRepository hashedGeocodeRepository;
    private final ProximityClient proximityClient;

    @Transactional
    public List<ProximityAmenityResponse> generateRecommendations(RecommendationRequestDto recommendationRequestDto) {

        log.info("generateRecommendations started. propertiesProvided={}, addressesCount={}",
                recommendationRequestDto.properties() != null
                        && !recommendationRequestDto.properties().isEmpty(),
                recommendationRequestDto.addresses() == null
                        ? 0 : recommendationRequestDto.addresses().size());

        // CASE 1: Properties are already provided
        if (recommendationRequestDto.properties() != null
                && !recommendationRequestDto.properties().isEmpty()) {

            log.info("CASE 1: Using provided properties, count={}, preferredAmenities={}",
                    recommendationRequestDto.properties().size(),
                    recommendationRequestDto.preferedAmenities());

            ProximityRequestDto proximityRequestDto =
                    new ProximityRequestDto(
                            recommendationRequestDto.properties(),
                            recommendationRequestDto.preferedAmenities()
                    );

            log.info("CASE 1: Calling proximity service with propertyCount={}",
                    recommendationRequestDto.properties().size());

            List<ProximityAmenityResponse> proximityAmenityResponse =
                    proximityClient.getAmenitiesDetails(proximityRequestDto);

            log.info("CASE 1: Proximity service result received, responseCount={}",
                    proximityAmenityResponse == null
                            ? 0 : proximityAmenityResponse.size());
            log.debug("CASE 1: Proximity result = {}", proximityAmenityResponse);

            return proximityAmenityResponse;
        }

        log.info("CASE 2: Addresses provided, addresses={}",
                recommendationRequestDto.addresses());

        // Step 1: Generate address hashes
        Map<String, String> addressHashes =
                recommendationRequestDto.addresses()
                        .stream()
                        .distinct()
                        .collect(Collectors.toMap(
                                AddressHashUtil::generateHash,
                                Function.identity()
                        ));

        log.info("Step 1: Generated address hashes, count={}", addressHashes.size());

        // Step 2: Fetch existing locations from DB
        Map<String, GeocodeProjection> existingLocationCoordinates =
                hashedGeocodeRepository
                        .findCoordinatesByAddressHashes(addressHashes.keySet())
                        .stream()
                        .collect(Collectors.toMap(
                                GeocodeProjection::getAddressHash,
                                Function.identity()
                        ));

        log.info("Step 2: Fetched existing locations from DB, count={}",
                existingLocationCoordinates.size());

        // Step 3: Store all resolved locations here.
        // PropertyEventDto doubles as the resolved-address carrier:
        // propertyId = addressHashId, plus latitude/longitude.
        Map<String, PropertyEventDto> allLocationCoordinates =
                new HashMap<>();

        // Step 4: Add existing DB locations
        existingLocationCoordinates.forEach((hash, location) ->
                allLocationCoordinates.put(
                        hash,
                        new PropertyEventDto(
                                location.getAddressHashId(),
                                location.getLatitude(),
                                location.getLongitude()
                        )
                )
        );

        log.info("Step 4: Added existing DB locations, count={}",
                allLocationCoordinates.size());

        // Step 5: Find missing hashes, geocode, save and add to same Map
        List<String> missingHashes =
                addressHashes.entrySet()
                        .stream()
                        .filter(entry ->
                                !allLocationCoordinates.containsKey(entry.getKey()))
                        .map(Map.Entry::getKey)
                        .toList();

        log.info("Step 5: Missing hashes to geocode, count={}, hashes={}",
                missingHashes.size(), missingHashes);

        missingHashes.forEach(addressHash -> {

            String address = addressHashes.get(addressHash);
            log.info("Step 5: Geocoding address = {}", address);

            // Call location provider router (OSM first, Google Maps fallback)
            GeoCodedLocationdto location =
                    locationProviderRouter.getLocation(address);

            log.info("Step 5: Geocoding result for address={}, latitude={}, longitude={}",
                    address, location.latitude(), location.longitude());

            // Create entity
            HashedGeocode entity = HashedGeocode.builder()
                    .addressHash(addressHash)
                    .latitude(location.latitude())
                    .longitude(location.longitude())
                    .build();

            // Save and retrieve generated addressHashId
            HashedGeocode saved =
                    hashedGeocodeRepository.save(entity);

            log.info("Step 5: Saved geocode to DB, addressHashId={}",
                    saved.getAddressHashId());

            // Add newly saved location to the same Map
            allLocationCoordinates.put(
                    addressHash,
                    new PropertyEventDto(
                            saved.getAddressHashId(),
                            saved.getLatitude(),
                            saved.getLongitude()
                    )
            );
        });

        log.info("Step 5: Geocoding complete, total locations resolved={}",
                allLocationCoordinates.size());

        // Step 6: Convert all resolved locations into a List.
        // propertyId carries the addressHashId so the proximity service
        // can key its responses on the same identifier.
        List<PropertyEventDto> resolvedProperties =
                new ArrayList<>(allLocationCoordinates.values());

        log.info("Step 6: Resolved properties ready, count={}",
                resolvedProperties.size());

        // Step 7: Call Proximity Service — same endpoint as the
        // provided-properties case, no separate address endpoint needed.
        ProximityRequestDto proximityRequestDto =
                new ProximityRequestDto(
                        resolvedProperties,
                        recommendationRequestDto.preferedAmenities()
                );

        log.info("Step 7: Calling proximity service with propertyCount={}, preferredAmenities={}",
                resolvedProperties.size(),
                recommendationRequestDto.preferedAmenities());

        List<ProximityAmenityResponse> proximityAmenityResponse = proximityClient.getAmenitiesDetails(proximityRequestDto);

        log.info("Step 7: Proximity service result received, responseCount={}",
                proximityAmenityResponse == null
                        ? 0 : proximityAmenityResponse.size());
        log.debug("Step 7: Proximity result = {}", proximityAmenityResponse);

        log.info("generateRecommendations completed successfully.");

        return proximityAmenityResponse;
    }
}
