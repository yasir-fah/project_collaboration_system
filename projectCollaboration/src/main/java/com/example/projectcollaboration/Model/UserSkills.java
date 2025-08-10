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
public class UserSkills {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "user id can't be empty")
    @Column(columnDefinition = "int not null")
    private Integer userId;

    @NotNull(message = "owner id can't be empty")
    @Column(columnDefinition = "int not null")
    private Integer skillId;    // could be unique


}
