package com.staywise.Recommendation_Service.service;

import com.staywise.Recommendation_Service.dto.DestinationDto;
import com.staywise.Recommendation_Service.model.GeocodedLocation;
import com.staywise.Recommendation_Service.repository.GeocodedLocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DestinationService {

    private final GeocodedLocationRepository geocodedLocationRepository;

    public List<DestinationDto> getLocations(String searchText)
    {
       return geocodedLocationRepository.findBySearchTextContainingIgnoreCase(searchText)
               .stream()
               .map(location->new DestinationDto(location.getLocationId(),location.getSearchText()))
               .toList();
    }
}
