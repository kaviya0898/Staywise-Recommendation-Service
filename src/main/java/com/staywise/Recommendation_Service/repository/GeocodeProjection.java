package com.staywise.Recommendation_Service.repository;

public interface GeocodeProjection {
    Long getAddressHashId();
    String getAddressHash();
    Double getLatitude();
    Double getLongitude();
}
