package com.example.projectcollaboration.Model.dto;

import jakarta.validation.constraints.*;

public record CreateUserRequest(

        @NotBlank(message = "user name can't be empty")
        String username,
        @Email(message = "email should be valid")
        @NotBlank
        String email,
        @NotBlank(message = "password can't be empty")
        String password,
        String bio,

        // location input (by user)
        @NotBlank(message = "city name can't be empty")
        String city,
        @NotBlank (message = "district can't be empty")
        String district,

        String countryCode,

        // optional; override default 25
        @Min(1) @Max(500) Integer defaultSearchRadiusKm
)
{}
