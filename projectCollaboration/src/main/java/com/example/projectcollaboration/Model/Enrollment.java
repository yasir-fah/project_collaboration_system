package com.example.projectcollaboration.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@Entity
@NoArgsConstructor
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "project id can't be empty")
    @Column(columnDefinition = "int not null")
    private Integer projectId;

    @NotNull(message = "user id can't be empty")
    @Column(columnDefinition = "int not null")
    private Integer userId;


    // detect <owner> then add him team member directly.  <deleted> => host deleted member. <cancelled> => user logout from team.
    @Pattern(regexp = "^(accepted|rejected|pending|owner|deleted|cancelled)$",message = "Status must be accept|reject|pending")
    @Column(columnDefinition = "varchar(10) not null default 'pending' check (status in ('accepted','rejected','pending','owner','deleted','cancelled'))")
    private String status = "pending";

    @NotNull(message = "skill can't be empty, you have to chose a skill to enroll at this project")
    @Column(columnDefinition = "int not null")
    private Integer skillId;

    @CreationTimestamp
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDate createdAt;

}
