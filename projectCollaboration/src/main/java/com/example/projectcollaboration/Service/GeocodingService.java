package com.example.projectcollaboration.Service;

public interface GeocodingService {
    GeocodeResult geocodeCityDistrict(String city, String district, String countryCode);
}