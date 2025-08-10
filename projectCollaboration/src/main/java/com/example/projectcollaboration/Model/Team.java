package com.example.projectcollaboration.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // PK

    @NotNull(message = "project id can't be empty")
    @Column(columnDefinition = "int not null unique")
    private Integer projectId;

    @NotEmpty(message = "name can't be empty")
    @Size(min = 1, max = 30, message = "name length should be 1-20")
    @Column(columnDefinition = "varchar(30) not null unique")
    private String name; // team name


}
