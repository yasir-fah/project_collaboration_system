package com.example.projectcollaboration.Service;

import com.example.projectcollaboration.Api.ApiException;
import com.example.projectcollaboration.Model.*;
import com.example.projectcollaboration.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectRequirementRepository projectRequirementRepository;
    private final UserSkillsRepository userSkillsRepository;
    private final SkillRepository skillRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberService teamMemberService;


    public List<Enrollment> getAllEnrollments(){
        return enrollmentRepository.findAll();
    }


    public void addEnrollment(Enrollment enrollment){

        // check if project exist
        Project project = projectRepository.findProjectById(enrollment.getProjectId());
        if(project == null){
            throw new ApiException("project not found");
        }

        // check if user exist
        User user = userRepository.findUserById(enrollment.getUserId());
        if(user == null){
            throw new ApiException("user not found");
        }

        // check if skill exist:
        Skill skill = skillRepository.findSkillById(enrollment.getSkillId());
        if(skill == null){
            throw new ApiException("skill not found");
        }

        // check if user is owner, if yes he will be enrolled directly & status = "owner"
        if(project.getOwner_id().equals(user.getId())){
            enrollment.setStatus("owner");
            enrollmentRepository.save(enrollment);
            throw new ApiException("owner enrolled & he is team host");
        }


        // check if user has skill when he tries to enroll at this project:
        UserSkills userSkills = userSkillsRepository.giveMeByUserIdAndSkillId(enrollment.getUserId(),enrollment.getSkillId());
        if(userSkills == null){
            throw new ApiException("user doesn't have this skill");
        }

        // then we have to go to the projectRequirement & check if skill is needed & quantity is >=1
        ProjectRequirement checkRequirement = projectRequirementRepository.giveMeProjectIdAndSkillId(enrollment.getProjectId(),enrollment.getSkillId());
        if(checkRequirement == null){
            enrollment.setStatus("rejected");
            enrollmentRepository.save(enrollment);
            throw new ApiException("skill not needed, or members are full for this skill");
        }

        Enrollment checkDuplicate = enrollmentRepository.giveMeEnrollmentByUserId(enrollment.getUserId());
        if(checkDuplicate != null){
                throw new ApiException("user already enrolled");
        }

        // user met the requirement and wait for host to accept.
        enrollmentRepository.save(enrollment);
    }


    public void updateEnrollment(Integer id, Enrollment enrollment){

        Enrollment oldEnrollment = enrollmentRepository.findEnrollmentById(id);
        if(oldEnrollment == null){
            throw new ApiException("enrollment not found");
        }

        Project project = projectRepository.findProjectById(enrollment.getProjectId());
        if(project == null){
            throw new ApiException("project not found");
        }

        User user = userRepository.findUserById(enrollment.getUserId());
        if(user == null){
            throw new ApiException("user not found");
        }

        UserSkills userSkills = userSkillsRepository.giveMeByUserIdAndSkillId(enrollment.getUserId(),enrollment.getSkillId());
        if(userSkills == null){
            throw new ApiException("user doesn't have this skill");
        }

        ProjectRequirement checkRequirement = projectRequirementRepository.giveMeProjectIdAndSkillId(enrollment.getProjectId(),enrollment.getSkillId());
        if(checkRequirement == null){
            enrollment.setStatus("rejected");
            enrollmentRepository.save(enrollment);
            throw new ApiException("skill not needed, or members are full for this skill");
        }

        oldEnrollment.setProjectId(enrollment.getProjectId());
        oldEnrollment.setUserId(enrollment.getUserId());
        oldEnrollment.setSkillId(enrollment.getSkillId());
        oldEnrollment.setStatus(enrollment.getStatus());

        enrollmentRepository.save(oldEnrollment);
    }



    public void deleteEnrollment(Integer id) {
        Enrollment oldEnrollment = enrollmentRepository.findEnrollmentById(id);

        if (oldEnrollment == null) {
            throw new ApiException("enrollment not found");
        }

        enrollmentRepository.delete(oldEnrollment);
    }


    /// 1st endpoint make the owner accept the pending people, with quantity respect
    public void acceptApplicant(Integer projectId,Integer ownerId, Integer applicantId){

        // check if project exist:
        Project project = projectRepository.findProjectById(projectId);
        if(project == null){
            throw new ApiException("project does not exist");
        }

        // check if owner exist:
        User owner = userRepository.findUserById(ownerId);
        if(owner == null){
            throw new ApiException("owner not exist");
        }

        // check from owner id of project
        if(!project.getOwner_id().equals(ownerId)){
            throw new ApiException("not the owner of the project");
        }

        if(ownerId.equals(applicantId)){
            throw new ApiException("owner is already in the project");
        }

        // check if applicant is existed:
        User applicant = userRepository.findUserById(applicantId);
        if(applicant ==  null){
            throw new ApiException("applicant not found");
        }

        Enrollment duplicateApplicant = enrollmentRepository.fiveMeEnrollmentByUserIdAccepted(applicantId);
        if(duplicateApplicant != null){
            throw new ApiException("user already accepted");
        }

        // check enrollment status of applicant:
        Enrollment applicantCheck = enrollmentRepository.giveMeEnrollmentByUserId(applicantId);
        if(applicantCheck == null){
            throw new ApiException("applicant not in enrollment or rejected before");
        }

        ProjectRequirement capacityCheck = projectRequirementRepository.giveMeProjectIdAndSkillId(projectId,applicantCheck.getSkillId());
        if(capacityCheck == null){
            throw new ApiException("capacity full can't accept this member right now");
        }


        applicantCheck.setStatus("accepted");

        // increase user point when accepted:
        applicant.setUserPoints(applicant.getUserPoints() + 1);
        userRepository.save(applicant);

        // increase the need of member at skill:
        capacityCheck.setMembers(capacityCheck.getMembers() - 1);
        enrollmentRepository.save(applicantCheck);
    }


    /// 4th extra endpoint, host can reject the applicant:
    public void rejectApplicant(Integer projectId, Integer ownerId, Integer applicantId) {

        // check if project exists
        Project project = projectRepository.findProjectById(projectId);
        if (project == null) {
            throw new ApiException("project does not exist");
        }

        // check if owner exists
        User owner = userRepository.findUserById(ownerId);
        if (owner == null) {
            throw new ApiException("owner not exist");
        }

        // verify ownership
        if (!project.getOwner_id().equals(ownerId)) {
            throw new ApiException("not the owner of the project");
        }

        // prevent rejecting yourself
        if (ownerId.equals(applicantId)) {
            throw new ApiException("owner cannot be rejected from their own project");
        }

        // check if applicant exists
        User applicant = userRepository.findUserById(applicantId);
        if (applicant == null) {
            throw new ApiException("applicant not found");
        }

        // check enrollment status
        Enrollment applicantCheck = enrollmentRepository.giveMeEnrollmentByUserId(applicantId);
        if (applicantCheck == null) {
            throw new ApiException("applicant not in enrollment or already handled before");
        }

        // reject only if still pending
        if (!"pending".equalsIgnoreCase(applicantCheck.getStatus())) {
            throw new ApiException("only pending applicants can be rejected");
        }

        // update status to rejected
        applicantCheck.setStatus("rejected");

        // decrease user point when get rejected:
        if(applicant.getUserPoints() >= 1){
            applicant.setUserPoints(applicant.getUserPoints() - 1);
            userRepository.save(applicant);
        }

        enrollmentRepository.save(applicantCheck);
    }



    /// 8th extra endpoint, user who status = 'pending', can cancel his enrollment.
    public void cancelPendingApplication(Integer userId){

        // check if there is enrollment with this id:
        Enrollment enrollment = enrollmentRepository.findEnrollmentByUserIdAndStatus(userId,"pending");
        if(enrollment == null){
            throw new ApiException("enrollment not found, or status not 'pending'");
        }

        if(!enrollment.getStatus().equals("pending")){
            throw new ApiException("status of enrollment must be 'pending'");
        }

        enrollment.setStatus("cancelled");
        enrollmentRepository.save(enrollment);

    }

    /// 11th extra endpoint enrollment of user:
    public List<Enrollment> getEnrollmentByUser(Integer userId){
         return enrollmentRepository.findEnrollmentByUserId(userId);
    }



    /// 12th endpoint: user enroll by his id:
    public void userEnroll(Enrollment enrollment, Integer userId){

        //check of project Exist:
        Project project = projectRepository.findProjectById(enrollment.getProjectId());
        if(project == null){
            throw new ApiException("project not found");
        }

        // check if user exist:
        User user = userRepository.findUserById(enrollment.getUserId());
        if(user == null){
            throw new ApiException("user not found");
        }

        // check if user id not equal the applicant on this enrollment:
        if(!user.getId().equals(userId)){
            throw new ApiException("user id not equal to the applicant of this enrollment");
        }

        // check if skill exist:
        Skill skill = skillRepository.findSkillById(enrollment.getSkillId());
        if(skill == null){
            throw new ApiException("skill not exist");
        }


        // check if user is owner of project:
        if(project.getOwner_id().equals(userId)){
            throw new ApiException("owner of project can't enroll to project he own");
        }


        // check if user has required skill:
        UserSkills userSkills = userSkillsRepository.giveMeByUserIdAndSkillId(enrollment.getUserId(),enrollment.getSkillId());
        if(userSkills == null){
            throw new ApiException("user doesn't have this skill");
        }

        // then we have to go to the projectRequirement & check if skill is needed & quantity is >=1
        ProjectRequirement checkRequirement = projectRequirementRepository.giveMeProjectIdAndSkillIdAndMembers(enrollment.getProjectId(),enrollment.getSkillId());
        if(checkRequirement == null){
            enrollment.setStatus("rejected");
            enrollmentRepository.save(enrollment);
            throw new ApiException("skill not needed, or members are full for this skill");
        }

        Enrollment checkDuplicate = enrollmentRepository.giveMeEnrollmentByUserId(enrollment.getUserId());
        if(checkDuplicate != null){
            throw new ApiException("user already enrolled");
        }

        // user met the requirement and wait for host to accept.]
        enrollmentRepository.save(enrollment);
    }



    /// helper method for owner enrollment:
    public void ownerEnrollment(Enrollment enrollment){
        enrollmentRepository.save(enrollment);
    }





}
