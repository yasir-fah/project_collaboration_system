package com.example.projectcollaboration.Model.dto;

import com.example.projectcollaboration.Model.Project;
import com.example.projectcollaboration.Model.GeoLocation;
import java.time.LocalDate;

public record ProjectResponse(
        Integer id,
        Integer ownerId,
        String title,
        String description,
        String status,
        LocalDate deadline,
        LocalDate startAt,
        LocalDate createdAt,
        String city,
        String district,
        String region,
        String countryCode,
        String locationName,
        Double latitude,
        Double longitude
) {
    public static ProjectResponse from(Project p) {
        GeoLocation g = p.getLocation();
        return new ProjectResponse(
                p.getId(),
                p.getOwner_id(),
                p.getTitle(),
                p.getDescription(),
                p.getStatus(),
                p.getDeadline(),
                p.getStartAt(),
                p.getCreatedAt(),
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
