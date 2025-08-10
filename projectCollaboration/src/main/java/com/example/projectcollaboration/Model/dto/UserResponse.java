package com.example.projectcollaboration.Model.dto;

import com.example.projectcollaboration.Model.User;
import com.example.projectcollaboration.Model.GeoLocation;

public record UserResponse(
        Integer id,
        String username,
        String email,
        String bio,
        Integer defaultSearchRadiusKm,
        String city,
        String district,
        String region,
        String countryCode,
        String locationName,
        Double latitude,
        Double longitude
) {
    public static UserResponse from(User u) {
        GeoLocation g = u.getHomeLocation();
        return new UserResponse(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getBio(),
                u.getDefaultSearchRadiusKm(),
                g.getCity(),
                g.getDistrict(),
                g.getRegion(),
                g.getCountryCode(),
                g.getLocationName(),
                g.getLatitude(),
                g.getLongitude()
        );
    }
}
