package com.example.projectcollaboration.Service;

import com.example.projectcollaboration.Api.ApiException;
import com.example.projectcollaboration.Model.*;
import com.example.projectcollaboration.Repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamMemberService {
    private final TeamMemberRepository teamMemberRepository;

    private final EnrollmentRepository enrollmentRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final ProjectRequirementRepository projectRequirementRepository;
    private final ProjectRepository projectRepository;

    public List<TeamMember> getAllTeamMembers(){
        return teamMemberRepository.findAll();
    }


    public void addTeamMember(TeamMember teamMember){

        // check from enrollment
        Enrollment enrollment = enrollmentRepository.findEnrollmentById(teamMember.getEnrollmentId());
        if(enrollment == null){
            throw new ApiException("enrollment not found");
        }

        // check from team:
        Team team = teamRepository.findTeamById(teamMember.getTeamId());
        if(team == null){
            throw new ApiException("team not exist");
        }

        // insure user join with his enrollment id, and no duplicate at enrollment (unique)
        TeamMember memberDuplicate = teamMemberRepository.giveMeTeamMemberByEnrollmentId(teamMember.getEnrollmentId());
        if(memberDuplicate != null){
            throw new ApiException("member with this enrollment id already member");
        }

        if(enrollment.getStatus().equals("rejected") || enrollment.getStatus().equals("pending")){
            throw new ApiException("status must be accepted to join the be a team member, wait for host to decide");
        }


        teamMemberRepository.save(teamMember);
    }

    public void updateMember(Integer id, TeamMember teamMember){

        TeamMember oldTeamMember = teamMemberRepository.findTeamMemberById(id);
        if(oldTeamMember == null){
            throw new ApiException("id not found");
        }

        Enrollment enrollment = enrollmentRepository.findEnrollmentById(teamMember.getEnrollmentId());
        if(enrollment == null){
            throw new ApiException("enrollment not found");
        }

        if(enrollment.getStatus().equals("reject") || enrollment.getStatus().equals("pending")){
            throw new ApiException("status must be accepted to join the be a team member");
        }

        oldTeamMember.setEnrollmentId(teamMember.getEnrollmentId());
        oldTeamMember.setTeamId(teamMember.getTeamId());
        oldTeamMember.setJoinedAt(teamMember.getJoinedAt());

        teamMemberRepository.save(oldTeamMember);
    }


    public void deleteTeamMember(Integer id) {

        // Find the member
        TeamMember oldTeamMember = teamMemberRepository.findTeamMemberById(id);
        if (oldTeamMember == null) {
            throw new ApiException("id not found");
        }

        // Get the enrollment for the member
        Enrollment memberEnrollment = enrollmentRepository.findEnrollmentById(oldTeamMember.getEnrollmentId());
        if (memberEnrollment == null) {
            throw new ApiException("enrollment not found for this member");
        }

        // Find the related project requirement
        ProjectRequirement projectReq = projectRequirementRepository
                .giveMeProjectIdAndSkillId(memberEnrollment.getProjectId(), memberEnrollment.getSkillId());
        if (projectReq == null) {
            throw new ApiException("project requirement not found for this member's skill");
        }

        // Increment requirement count by 1
        projectReq.setMembers(projectReq.getMembers() + 1);
        projectRequirementRepository.save(projectReq);

        // Mark enrollment as deleted
        memberEnrollment.setStatus("deleted");
        enrollmentRepository.save(memberEnrollment);

        // Delete the team member
        teamMemberRepository.delete(oldTeamMember);

    }


    ///  2nd endpoint, owner can delete a team member (member), from the team
    public void deleteMember(Integer ownerMember, Integer memberId) {

        // check if owner exist at members:
        TeamMember owner = teamMemberRepository.findTeamMemberById(ownerMember);
        if(owner == null){
            throw new ApiException("owner id not found");
        }

        /// A- check if he is owner of project:
        // 1- get the enrollment of this id:
        Enrollment ownerEnrollment = enrollmentRepository.findEnrollmentById(owner.getEnrollmentId());

        // 2- get project of this enrollment:
        Project project = projectRepository.findProjectById(ownerEnrollment.getProjectId());

        // 3- check if the ownerMember is the real owner of project:
        if(!project.getOwner_id().equals(ownerMember)){
            throw new ApiException("owner not the real owner of this project");
        }

        /// B- check if member exist:
        TeamMember member = teamMemberRepository.findTeamMemberById(memberId);
        if(member == null){
            throw new ApiException("member id not found");
        }


        // check if host and member belong to the same team
        if(!owner.getTeamId().equals(member.getTeamId())){
            throw new ApiException("they doesn't belong to same team");
        }

        // increment the deleted requirement by 1 depend on user skill.
           Enrollment memberEnrollment = enrollmentRepository.findEnrollmentById(member.getEnrollmentId());

           ProjectRequirement projectReq = projectRequirementRepository.giveMeProjectIdAndSkillIdAndMembers(memberEnrollment.getProjectId(),memberEnrollment.getSkillId());
           projectReq.setMembers(projectReq.getMembers() + 1);
           projectRequirementRepository.save(projectReq);

           memberEnrollment.setStatus("deleted");
           enrollmentRepository.save(memberEnrollment);

           teamMemberRepository.delete(member);
    }


    /// 6th extra endpoint, make owner add a member
    @Transactional
    public void addMember(TeamMember newMember, Integer ownerUserId) {

        // 0) Basic null checks
        if (newMember == null) throw new ApiException("teamMember body is required");
        if (newMember.getTeamId() == null) throw new ApiException("teamId is required");
        if (newMember.getEnrollmentId() == null) throw new ApiException("enrollmentId is required");

        // 1) Fetch the team and its project
        Team team = teamRepository.findTeamById(newMember.getTeamId());
        if (team == null) throw new ApiException("team not found");

        Project project = projectRepository.findProjectById(team.getProjectId());
        if (project == null) throw new ApiException("project not found for this team");

        // 2) Verify the passed ownerUserId is the real project owner
        if (!project.getOwner_id().equals(ownerUserId)) {
            throw new ApiException("ownerUserId is not the real owner of this project");
        }

        // 3) Fetch the member's enrollment
        Enrollment enrollment = enrollmentRepository.findEnrollmentById(newMember.getEnrollmentId());
        if (enrollment == null) throw new ApiException("enrollment not found");

        // 4) The enrollment must belong to the SAME project as the team
        if (!project.getId().equals(enrollment.getProjectId())) {
            throw new ApiException("enrollment does not belong to this project's team");
        }

        // 5) Enrollment status must allow joining the team
        String st = enrollment.getStatus();
        // accept "owner" or "accepted" only
        if (!"accepted".equalsIgnoreCase(st) && !"owner".equalsIgnoreCase(st)) {
            throw new ApiException("enrollment must be accepted by owner before joining the team");
        }

        // 6) Prevent duplicate membership for the same enrollment
        TeamMember existing = teamMemberRepository.giveMeTeamMemberByEnrollmentId(enrollment.getId());
        if (existing != null) {
            throw new ApiException("member with this enrollment id is already a team member");
        }

        // 7) (Optional but strict) ensure the provided teamId equals the team of this project
        if (!newMember.getTeamId().equals(team.getId())) {
            throw new ApiException("provided teamId does not match target team");
        }

        // 8) Save the new team member
        teamMemberRepository.save(newMember);
    }


}


