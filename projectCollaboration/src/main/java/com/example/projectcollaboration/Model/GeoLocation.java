package com.example.projectcollaboration.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Embeddable
@Data
public class GeoLocation {

    @NotNull @DecimalMin("-90.0")  @DecimalMax("90.0")
    @Column(nullable = false)
    private Double latitude;

    @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
    @Column(nullable = false)
    private Double longitude;

    // inputs your UI will collect
    @Size(max = 100)
    private String city; // user will enter it

    @Size(max = 100)
    private String district; // user will enter it

    // filled by API or left null
    @Size(max = 100)
    private String region;

    @Size(max = 3)  // HERE returns "SAU"
    private String countryCode;

    @Size(max = 150)
    private String locationName;   // label from HERE

    @Size(max = 120)
    private String placeId;        // id from HERE


}
