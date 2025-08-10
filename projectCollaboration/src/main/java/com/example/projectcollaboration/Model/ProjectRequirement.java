package com.example.projectcollaboration.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Entity
@NoArgsConstructor
public class ProjectRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "skill id can't be empty")
    @Column(columnDefinition = "int not null")
    private Integer skillId;

    @NotNull(message = "project id can't be empty")
    @Column(columnDefinition = "int not null")
    private Integer projectId;

    @NotNull(message = "members can't be null")
//    @Min(value = 1, message = "minimum member of each requirement should be 1")
    @Column(columnDefinition = "int not null")
    private Integer members;

}
