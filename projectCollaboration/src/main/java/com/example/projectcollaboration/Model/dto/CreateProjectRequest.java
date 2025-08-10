package com.example.projectcollaboration.Model.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateProjectRequest(
        @NotNull(message = "owner id can't be empty")
        Integer owner_id,
        @NotBlank(message ="title id can't be empty" )
        @Size(min = 5, max = 30)
        String title,
        @NotBlank(message = "description id can't be empty")
        @Size(min = 10, max = 150)
        String description,
        @NotBlank(message = "status id can't be empty")
        @Pattern(regexp = "^(start|end|pending)$")
        String status,
        @NotNull
        @FutureOrPresent
        LocalDate deadline,
        @NotNull
        @FutureOrPresent
        LocalDate startAt,

        // location input (required)
        @NotBlank String city,
        @NotBlank String district,
        // optional; default "SAU"
        String countryCode
) {}
