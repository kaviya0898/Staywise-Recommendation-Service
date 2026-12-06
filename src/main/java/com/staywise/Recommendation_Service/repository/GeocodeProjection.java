package com.staywise.Recommendation_Service.repository;

public interface GeocodeProjection {
    String getAddressHash();
    Double getLatitude();
    Double getLongitude();
}
