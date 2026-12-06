package com.staywise.Recommendation_Service.dto;
import com.staywise.common.dto.dto.PropertyLocationDto;
import com.staywise.common.dto.enums.*;
import java.util.List;

public record RecommendationRequestDto(
        List<String> addresses,
       List<PropertyLocationDto> properties,
        List<CommutePreference> commutePreferences,
        List<String> preferedAmenities) {
}
