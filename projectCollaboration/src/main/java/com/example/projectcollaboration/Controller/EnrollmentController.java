package com.example.projectcollaboration.Controller;

import com.example.projectcollaboration.Api.ApiResponse;
import com.example.projectcollaboration.Model.Enrollment;
import com.example.projectcollaboration.Service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllEnrollments() {
        return ResponseEntity.status(200).body(enrollmentService.getAllEnrollments());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addEnrollment(@Valid @RequestBody Enrollment enrollment, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        enrollmentService.addEnrollment(enrollment);
        return ResponseEntity.status(200).body(new ApiResponse("enrollment added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateEnrollment(@PathVariable Integer id,
                                              @Valid @RequestBody Enrollment enrollment,
                                              Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400)
                    .body(errors.getFieldError().getDefaultMessage());
        }
        enrollmentService.updateEnrollment(id, enrollment);
        return ResponseEntity.status(200).body(new ApiResponse("enrollment updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEnrollment(@PathVariable Integer id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.status(200).body(new ApiResponse("enrollment deleted successfully"));
    }


    /// 1st endpoint for accepts applicant
    @PutMapping("/update/applicant/accept/{projId}/{ownerId}/{applicantId}")
    public ResponseEntity<?> acceptApplicant(@PathVariable Integer projId,@PathVariable Integer ownerId,@PathVariable Integer applicantId){
        enrollmentService.acceptApplicant(projId,ownerId,applicantId);
        return ResponseEntity.status(200).body(new ApiResponse("applicant status changed successfully ACCEPTED"));
    }


    ///  4th endpoint for reject Applicant
    @PutMapping("update/applicant/reject/{projId}/{ownerId}/{applicantId}")
    public ResponseEntity<?> rejectApplicant(@PathVariable Integer projId,@PathVariable Integer ownerId,@PathVariable Integer applicantId){
        enrollmentService.rejectApplicant(projId,ownerId,applicantId);
        return ResponseEntity.status(200).body(new ApiResponse("applicant status changed successfully REJECTED"));
    }


    ///  8th endpoint
    @PutMapping("/update/enrollment/status/{applicantId}")
    public ResponseEntity<?> cancelPendingApplication(@PathVariable Integer applicantId){
        enrollmentService.cancelPendingApplication(applicantId);
        return ResponseEntity.status(200).body(new ApiResponse("applicant with id ("+applicantId+") cancelled their enrollment"));
    }


    /// 11th extra endpoint:
    @GetMapping("/get/enrollment/user/{userId}")
    public ResponseEntity<?> getEnrollmentByUser(@PathVariable Integer userId){
        return ResponseEntity.status(200).body(enrollmentService.getEnrollmentByUser(userId));
    }


    /// 12th extra endpoint:
    @PostMapping("add/enrolling/{userId}")
    public ResponseEntity<?> userEnroll(@Valid @RequestBody Enrollment enrollment,@PathVariable Integer userId,Errors errors){
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        enrollmentService.userEnroll(enrollment,userId);
        return ResponseEntity.status(200).body(new ApiResponse("user enrolled successfully"));
    }

}
