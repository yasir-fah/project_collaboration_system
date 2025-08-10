package com.example.projectcollaboration.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@Entity
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "username can't be empty")
    @Size(min = 5, max = 20, message = "name length should be 5-20")
    @Column(columnDefinition = "varchar(20) not null unique")
    private String username;


    @Email(message = "email should be valid")
    @Column(nullable = false, unique = true)
    private String email;


    @NotEmpty(message = "password can't be empty")
    @Size(min = 8,max = 255, message = "password's length should be 8 at least up to 255 and contain upper & lower case & number")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")
    @Column(columnDefinition = "varchar(255) not null")
    private String password;


    @NotEmpty(message = "bio can't be empty")
    @Size(min = 15, message = "bio should be 15 characters at least")
    @Column(columnDefinition = "varchar(100) not null")
    private String bio;


    @Column(columnDefinition = "int not null")
    private Integer userPoints = 0;


    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDate createdAt;


    @LastModifiedDate
    @Column(nullable = false)
    private LocalDate updatedAt;


    /// added for location calculations:
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude",     column = @Column(name = "home_lat", nullable = false)),
            @AttributeOverride(name = "longitude",    column = @Column(name = "home_lon", nullable = false)),
            @AttributeOverride(name = "city",         column = @Column(name = "home_city")),
            @AttributeOverride(name = "district",     column = @Column(name = "home_district")),
            @AttributeOverride(name = "region",       column = @Column(name = "home_region")),
            @AttributeOverride(name = "countryCode",  column = @Column(name = "home_country")),
            @AttributeOverride(name = "locationName", column = @Column(name = "home_label")),
            @AttributeOverride(name = "placeId",      column = @Column(name = "home_place_id"))
    })
    private GeoLocation homeLocation;


    @jakarta.validation.constraints.Min(1)
    @jakarta.validation.constraints.Max(500)
    @Column(nullable = false)
    private Integer defaultSearchRadiusKm = 25;

}
