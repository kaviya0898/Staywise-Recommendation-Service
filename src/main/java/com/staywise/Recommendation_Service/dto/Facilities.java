package com.staywise.Recommendation_Service.dto;

import com.staywise.Recommendation_Service.enums.FacilityPreference;

public record Facilities(Long facilityId, String facilityName, String facilityGoogleName, FacilityPreference facilityPreference) {
}
