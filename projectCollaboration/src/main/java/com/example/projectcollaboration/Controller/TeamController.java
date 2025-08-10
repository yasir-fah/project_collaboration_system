package com.example.projectcollaboration.Controller;

import com.example.projectcollaboration.Api.ApiResponse;
import com.example.projectcollaboration.Model.Team;
import com.example.projectcollaboration.Service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllTeams() {
        return ResponseEntity.status(200).body(teamService.getAllTeams());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addTeam(@Valid @RequestBody Team team, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        teamService.addTeam(team);
        return ResponseEntity.status(200).body(new ApiResponse("team added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateTeam(@PathVariable Integer id,
                                        @Valid @RequestBody Team team,
                                        Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        teamService.updateTeam(id, team);
        return ResponseEntity.status(200).body(new ApiResponse("team updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteTeam(@PathVariable Integer id) {
        teamService.deleteTeam(id);
        return ResponseEntity.status(200).body(new ApiResponse("team deleted successfully"));
    }
}
