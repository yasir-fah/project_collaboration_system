package com.example.projectcollaboration.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Entity
@NoArgsConstructor
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "username can't be empty")
    @Size(min = 2, max = 25, message = "name length should be 2-25")
    @Column(columnDefinition = "varchar(25) not null unique")
    private String name; // this attribute should be present in the system by default


    @Column(columnDefinition = "int not null")
    private Integer skillPoints = 0;

}
