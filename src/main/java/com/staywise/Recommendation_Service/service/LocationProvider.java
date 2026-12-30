package com.staywise.Recommendation_Service.service;

import com.staywise.Recommendation_Service.dto.GeoCodedLocationdto;

public interface LocationProvider {

    GeoCodedLocationdto getLocation(String searchText);
}
