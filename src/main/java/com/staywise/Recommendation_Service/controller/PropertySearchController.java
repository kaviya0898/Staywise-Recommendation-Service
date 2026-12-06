package com.staywise.Recommendation_Service.controller;

import com.staywise.Recommendation_Service.dto.PropertySearchRequestDto;
import com.staywise.Recommendation_Service.service.PropertySearchService;
import com.staywise.common.dto.dto.PropertySearchPageResponseDto;
import com.staywise.common.dto.dto.PropertySearchResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("v1/recommendation")
public class PropertySearchController {

    private final PropertySearchService propertySearchService;

    @PostMapping("/search")
    public ResponseEntity<PropertySearchPageResponseDto> searchProperties(@Valid @RequestBody PropertySearchRequestDto request) {
        log.info("Property search request received for destination: {}", request.destination());
        PropertySearchPageResponseDto properties = propertySearchService.searchProperties(request);
        return ResponseEntity.ok(properties);
    }
}
