package com.staywise.Recommendation_Service.controller;

import com.staywise.Recommendation_Service.apiResponse.ApiResponse;
import com.staywise.Recommendation_Service.dto.DestinationDto;
import com.staywise.Recommendation_Service.service.DestinationService;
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
public class DestinationController {

    private final DestinationService destinationService;

    @PostMapping("/destination")
    public ResponseEntity<ApiResponse<List<DestinationDto>>> getDestination(@RequestHeader("X-User-Id") String userId, @RequestParam("searchText") String searchText)
    {
        List<DestinationDto> destinationList=destinationService.getLocations(searchText);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>("Matched destination or area",destinationList,HttpStatus.OK.value()));
    }
}
