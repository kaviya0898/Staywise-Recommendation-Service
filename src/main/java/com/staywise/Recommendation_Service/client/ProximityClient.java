package com.staywise.Recommendation_Service.client;

import com.staywise.common.dto.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name="PROXIMITY-SERVICE")
public interface ProximityClient {

    @PostMapping("/v1/proximity/search")
    List<ProximityPropertyDto> searchProperties(@RequestBody ProximitySearchRequestDto proximitySearchRequestDto);

    @PostMapping("/v1/proximity/amenities-fetch")
    List<ProximityAmenityResponse> getAmenitiesDetails(@RequestBody ProximityRequestDto proximityRequestDto);

}
