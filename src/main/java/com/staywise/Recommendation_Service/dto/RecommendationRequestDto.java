package com.staywise.Recommendation_Service.dto;
import com.staywise.common.dto.dto.PropertyEventDto;

import com.staywise.common.dto.enums.*;
import java.util.List;

public record RecommendationRequestDto(

        List<String> addresses,
       List<PropertyEventDto> properties,
        List<CommutePreference> commutePreferences,
        List<String> preferedAmenities) {
}
