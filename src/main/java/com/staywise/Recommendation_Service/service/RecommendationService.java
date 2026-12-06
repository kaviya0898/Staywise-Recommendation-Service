package com.staywise.Recommendation_Service.service;

import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;
import com.staywise.Recommendation_Service.dto.RecommendationRequestDto;
import com.staywise.Recommendation_Service.repository.GeocodeProjection;
import com.staywise.Recommendation_Service.repository.HashedGeocodeRepository;
import com.staywise.Recommendation_Service.util.AddressHashUtil;
import com.staywise.common.dto.dto.ProximityRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final AddressHashUtil addressHashUtil;
    private final LocationProvider locationProvider;
    private final HashedGeocodeRepository hashedGeocodeRepository;

    public void generateRecommendations(RecommendationRequestDto recommendationRequestDto)
    {

        if (recommendationRequestDto.properties() != null
                && !recommendationRequestDto.properties().isEmpty()) {

            ProximityRequestDto proximityRequestDto =
                    new ProximityRequestDto(
                            null,
                            recommendationRequestDto.properties(),
                            recommendationRequestDto.preferedAmenities()
                    );

        }
         else {
           Map<String,String> addressHashes=recommendationRequestDto.addresses()
                   .stream().distinct()
                   .collect(Collectors.toMap(
                           AddressHashUtil::generateHash,
                           Function.identity()
                   ));
             Map<String, GeocodeProjection> existingLocationCoordinates =
                     hashedGeocodeRepository
                             .findCoordinatesByAddressHashes(addressHashes.keySet())
                             .stream()
                             .collect(Collectors.toMap(
                                     GeocodeProjection::getAddressHash,
                                     Function.identity()
                             ));
         List<String> missingAddress=addressHashes.entrySet().stream()
                 .filter(entry->!existingLocationCoordinates.containsKey(entry.getKey()))
                 .map(Map.Entry::getValue)
                 .toList();
         Map<String,GeoCodedLocationdto> newLocationCoordinates=missingAddress.stream()
                 .collect(Collectors.toMap(
                         Function.identity(),
                         locationProvider::getLocation
                 ));
         Long propertyId=


         }
    }
}
