package com.staywise.Recommendation_Service.controller;

import com.staywise.Recommendation_Service.apiResponse.ApiResponse;
import com.staywise.Recommendation_Service.dto.RecommendationRequestDto;
import com.staywise.Recommendation_Service.service.RecommendationService;
import com.staywise.common.dto.dto.ProximityAmenityResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/recommendation")
@Slf4j
@RequiredArgsConstructor
public class RecommendationController {
    private final RecommendationService recommendationService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<List<ProximityAmenityResponse>>> generateRecommendation(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody RecommendationRequestDto recommendationRequestDto) {

        log.info("Generating recommendations for userId: {}", userId);

       List<ProximityAmenityResponse> amenitiesResults= recommendationService.generateRecommendations(recommendationRequestDto);

        ApiResponse<List<ProximityAmenityResponse>> response = new ApiResponse<>("Recommendations generated successfully", amenitiesResults, HttpStatus.OK.value());

        return ResponseEntity.ok(response);
    }

}
