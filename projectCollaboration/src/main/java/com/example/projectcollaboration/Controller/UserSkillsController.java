package com.example.projectcollaboration.Controller;

import com.example.projectcollaboration.Api.ApiResponse;
import com.example.projectcollaboration.Model.UserSkills;
import com.example.projectcollaboration.Service.UserSkillsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user-skills")
@RequiredArgsConstructor
public class UserSkillsController {

    private final UserSkillsService userSkillsService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllUserSkills() {
        return ResponseEntity.status(200).body(userSkillsService.getAllUserSkills());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addUserSkill(@Valid @RequestBody UserSkills userSkills, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        userSkillsService.addUserSkill(userSkills);
        return ResponseEntity.status(200).body(new ApiResponse("user skill added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateUserSkill(@PathVariable Integer id, @Valid @RequestBody UserSkills userSkills, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        userSkillsService.updateUserSkill(id, userSkills);
        return ResponseEntity.status(200).body(new ApiResponse("user skill updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteUserSkill(@PathVariable Integer id) {
        userSkillsService.deleteUserSkill(id);
        return ResponseEntity.status(200).body(new ApiResponse("user skill deleted successfully"));
    }


    /// 10th extra endpoint:
    @GetMapping("/get/skill/users/{skillId}")
    public ResponseEntity<?> findUserWithSkill(@PathVariable Integer skillId){
        return ResponseEntity.status(200).body(userSkillsService.findUserWithSkill(skillId));
    }
}
