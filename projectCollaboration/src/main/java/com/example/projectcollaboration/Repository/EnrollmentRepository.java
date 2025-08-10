package com.example.projectcollaboration.Repository;

import com.example.projectcollaboration.Model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment,Integer> {
    Enrollment findEnrollmentById(Integer id);

    @Query("select e from Enrollment e where e.userId=:userId and e.status='pending'")
    Enrollment giveMeEnrollmentByUserId(Integer userId);

    @Query("select e from Enrollment e where e.userId=:userId and e.status='accepted'")
    Enrollment fiveMeEnrollmentByUserIdAccepted(Integer userId);

    Enrollment findEnrollmentByUserIdAndStatus(Integer userId, String status);


    List<Enrollment> findEnrollmentByUserId(Integer userId);
}
