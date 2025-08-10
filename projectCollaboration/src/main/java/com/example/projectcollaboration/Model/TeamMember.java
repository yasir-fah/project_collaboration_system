package com.example.projectcollaboration.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@Entity
@NoArgsConstructor
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "team id can't be empty")
    @Column(columnDefinition = "int not null")
    private Integer teamId;

    @NotNull(message = "enrollment id can't be empty")
    @Column(columnDefinition = "int not null unique")
    private Integer enrollmentId;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDate joinedAt;


}
