package com.example.projectcollaboration.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@Entity
@NoArgsConstructor
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "owner id can't be empty")
    @Column(columnDefinition = "int not null")
    private Integer owner_id; //foreign key from user

    @NotEmpty(message = "title can't be empty")
    @Size(min = 5, max = 30, message = "title length should be 5-20")
    @Column(columnDefinition = "varchar(30) not null unique")
    private String title;

    @NotEmpty(message = "description can't be empty")
    @Size(min = 10, max = 150, message = "name length should be 10-150")
    @Column(columnDefinition = "varchar(150) not null")
    private String description;

    @NotEmpty(message = "status can't be empty")
    @Pattern(regexp = "^(start|end|pending)$",message = "Status must be start|end|pending")
//    @Column(columnDefinition = "varchar(7) not null check(status=start or status=end or status=pending)")
    private String status;

    @NotNull(message = "deadline must not be empty")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @FutureOrPresent
    @Column(nullable = false)
    private LocalDate deadline;

    @NotNull(message = "deadline must not be empty")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @FutureOrPresent
    @Column(nullable = false)
    private LocalDate startAt;  // could be useless

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDate createdAt;


    /// added for location feature:
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude",     column = @Column(name = "proj_lat", nullable = false)),
            @AttributeOverride(name = "longitude",    column = @Column(name = "proj_lon", nullable = false)),
            @AttributeOverride(name = "city",         column = @Column(name = "proj_city")),
            @AttributeOverride(name = "district",     column = @Column(name = "proj_district")),
            @AttributeOverride(name = "region",       column = @Column(name = "proj_region")),
            @AttributeOverride(name = "countryCode",  column = @Column(name = "proj_country")),
            @AttributeOverride(name = "locationName", column = @Column(name = "proj_label")),
            @AttributeOverride(name = "placeId",      column = @Column(name = "proj_place_id"))
    })
    private GeoLocation location;


}
