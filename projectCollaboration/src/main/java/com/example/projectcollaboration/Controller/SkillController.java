package com.example.projectcollaboration.Controller;

import com.example.projectcollaboration.Api.ApiResponse;
import com.example.projectcollaboration.Model.Skill;
import com.example.projectcollaboration.Service.SkillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/skill")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllSkills() {
        return ResponseEntity.status(200).body(skillService.getAllSkills());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addSkill(@Valid @RequestBody Skill skill, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        skillService.addSkill(skill);
        return ResponseEntity.status(200).body(new ApiResponse("skill added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateSkill(@PathVariable Integer id,
                                         @Valid @RequestBody Skill skill,
                                         Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        skillService.updateSkill(id, skill);
        return ResponseEntity.status(200).body(new ApiResponse("skill updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteSkill(@PathVariable Integer id) {
        skillService.deleteSkill(id);
        return ResponseEntity.status(200).body(new ApiResponse("skill deleted successfully"));
    }


    ///  3rd extra endpoint;
    @GetMapping("/get/most-demand")
    public ResponseEntity<?> getMostDemandSkills(){
        return ResponseEntity.status(200).body(skillService.getMostDemandSkills());
    }
}
