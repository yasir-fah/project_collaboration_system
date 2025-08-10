package com.example.projectcollaboration.Controller;

import com.example.projectcollaboration.Api.ApiResponse;
import com.example.projectcollaboration.Model.Project;
import com.example.projectcollaboration.Model.dto.CreateProjectRequest;
import com.example.projectcollaboration.Service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllProjects() {
        return ResponseEntity.status(200).body(projectService.getAllProjects());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addProject(@Valid @RequestBody Project project, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }

        projectService.addProject(project);
        return ResponseEntity.status(200).body(new ApiResponse("project added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Integer id,
                                           @Valid @RequestBody Project project,
                                           Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }

        projectService.updateProject(id, project);
        return ResponseEntity.status(200).body(new ApiResponse("project updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Integer id) {
        projectService.deleteProject(id);
        return ResponseEntity.status(200).body(new ApiResponse("project deleted successfully"));
    }


    @PostMapping("/add/project/{ownerId}")
    public ResponseEntity<?> userAddProject(@Valid @RequestBody CreateProjectRequest project, @PathVariable Integer ownerId, Errors errors){
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        projectService.userAddProject(project,ownerId);
        return ResponseEntity.status(200).body(new ApiResponse("project added successfully"));
    }
}
