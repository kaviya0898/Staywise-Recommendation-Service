package com.staywise.Recommendation_Service.dto;

import com.staywise.Recommendation_Service.enums.RankingFactor;
import com.staywise.common.dto.enums.ModeOfTransport;

import java.math.BigDecimal;
import java.util.List;

public record SearchPropertyRequestDto(Long locationId,
                                       String searchText,
                                       String listingType,

                                       List<String> propertyTypes,

                                       BigDecimal minBudget,
                                       BigDecimal maxBudget,

                                       ModeOfTransport modeOfTransport,

                                       Double preferredDistance,
                                       List<Facilities> preferredFacilities,
                                       List<RankingFactor> rankingFactors) {
}
