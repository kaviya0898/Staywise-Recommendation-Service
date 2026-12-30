package com.staywise.Recommendation_Service.client;

import com.staywise.Recommendation_Service.apiResponse.ApiResponse;
import com.staywise.Recommendation_Service.config.FeignConfig;
import com.staywise.common.dto.dto.PropertyInternalSearchRequestDto;
import com.staywise.common.dto.dto.PropertySearchPageResponseDto;
import com.staywise.common.dto.dto.PropertySearchResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name="PROPERTY-SERVICE", configuration = FeignConfig.class)
public interface PropertyServiceClient {

    @PostMapping("/v1/property/search")
    ApiResponse<PropertySearchPageResponseDto> searchProperties(@RequestBody PropertyInternalSearchRequestDto request);
}
