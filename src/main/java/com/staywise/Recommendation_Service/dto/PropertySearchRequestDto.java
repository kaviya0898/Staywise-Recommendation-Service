package com.staywise.Recommendation_Service.dto;


import com.staywise.common.dto.enums.ListingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record PropertySearchRequestDto(

        Long locationId,
        @NotBlank
        @Size(max = 1000)
        String destination,

        List<ListingType> listingType,
        Integer page,
        Integer size,

        Double maxDistanceKm) {
}
