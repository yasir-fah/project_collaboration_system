package com.example.projectcollaboration.Controller;

import com.example.projectcollaboration.Api.ApiResponse;
import com.example.projectcollaboration.Model.ProjectRequirement;
import com.example.projectcollaboration.Service.ProjectRequirementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/project-requirements")
@RequiredArgsConstructor
public class ProjectRequirementController {

    private final ProjectRequirementService projectRequirementService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllRequirements() {
        return ResponseEntity.status(200).body(projectRequirementService.getAllRequirements());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addRequirement(@Valid @RequestBody ProjectRequirement projectRequirement,
                                            Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        projectRequirementService.addRequirement(projectRequirement);
        return ResponseEntity.status(200).body(new ApiResponse("requirement added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateRequirement(@PathVariable Integer id,
                                               @Valid @RequestBody ProjectRequirement projectRequirement,
                                               Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        projectRequirementService.updateRequirement(id, projectRequirement);
        return ResponseEntity.status(200).body(new ApiResponse("requirement updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteRequirement(@PathVariable Integer id) {
        projectRequirementService.deleteRequirement(id);
        return ResponseEntity.status(200).body(new ApiResponse("requirement deleted successfully"));
    }


    @PostMapping("/add/by-owner/{ownerId}")
    public ResponseEntity<?> addRequirementByOwner(@Valid @RequestBody ProjectRequirement projectRequirement,@PathVariable Integer ownerId,
                                                   Errors errors){
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        projectRequirementService.addRequirementByOwner(projectRequirement,ownerId);
        return ResponseEntity.status(200).body(new ApiResponse("requirement added successfully"));

    }

}
