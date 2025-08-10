package com.example.projectcollaboration.Controller;

import com.example.projectcollaboration.Api.ApiResponse;
import com.example.projectcollaboration.Model.TeamMember;
import com.example.projectcollaboration.Service.TeamMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/team-members")
@RequiredArgsConstructor
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllTeamMembers() {
        return ResponseEntity.status(200).body(teamMemberService.getAllTeamMembers());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addTeamMember(@Valid @RequestBody TeamMember teamMember, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        teamMemberService.addTeamMember(teamMember);
        return ResponseEntity.status(200).body(new ApiResponse("team member added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateTeamMember(@PathVariable Integer id,
                                              @Valid @RequestBody TeamMember teamMember,
                                              Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        teamMemberService.updateMember(id, teamMember);
        return ResponseEntity.status(200).body(new ApiResponse("team member updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteTeamMember(@PathVariable Integer id) {
        teamMemberService.deleteTeamMember(id);
        return ResponseEntity.status(200).body(new ApiResponse("team member deleted successfully"));
    }

    /// 2nd extra endpoint
    @DeleteMapping("/delete/member/{hostId}/{memberId}")
    public ResponseEntity<?> deleteMember(@PathVariable Integer hostId,
                                          @PathVariable Integer memberId) {
        teamMemberService.deleteMember(hostId, memberId);
        return ResponseEntity.status(200).body(new ApiResponse("member deleted successfully by host"));
    }

    /// 6th endpoint:
    @PostMapping("/add/by-host/{hostId}")
    public ResponseEntity<?> addMemberByHost(@Valid @RequestBody TeamMember teamMember, @PathVariable Integer hostId, Errors errors){
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        teamMemberService.addMember(teamMember,hostId);
        return ResponseEntity.status(200).body(new ApiResponse("member added successfully by host"));
    }




}
