package com.example.projectcollaboration.Model.dto;

import java.time.LocalDate;

public record NearbyProjectResponse(
        Integer id,
        Integer ownerId,
        String title,
        String description,
        String status,
        LocalDate deadline,
        LocalDate startAt,
        String city,
        String district,
        Double latitude,
        Double longitude,
        double distanceKm
) {}
