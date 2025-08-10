package com.example.projectcollaboration.Service;


import com.example.projectcollaboration.Api.ApiException;
import com.example.projectcollaboration.Model.Project;
import com.example.projectcollaboration.Model.ProjectRequirement;
import com.example.projectcollaboration.Model.Skill;
import com.example.projectcollaboration.Repository.ProjectRepository;
import com.example.projectcollaboration.Repository.ProjectRequirementRepository;
import com.example.projectcollaboration.Repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectRequirementService {
    private final ProjectRequirementRepository projectRequirementRepository;

    private final ProjectRepository projectRepository;
    private final SkillRepository skillRepository;

    public List<ProjectRequirement> getAllRequirements(){
        return projectRequirementRepository.findAll();
    }


    public void addRequirement(ProjectRequirement projectRequirement){

        // check if project exist
        Project project = projectRepository.findProjectById(projectRequirement.getProjectId());
        if(project == null){
            throw new ApiException("project not exist");
        }

        // check if skill exist
        Skill skill = skillRepository.findSkillById(projectRequirement.getSkillId());
        if(skill == null){
            throw new ApiException("skill not exist");
        }

        if(projectRequirement.getMembers() <1){
            throw new ApiException("minimum member of each requirement should be 1");
        }

        String status = project.getStatus();
        if(status.equalsIgnoreCase("end") || status.equalsIgnoreCase("start")){
            throw new ApiException("you can't add requirement to this project right now");
        }

        // increase the point of skill that needed in this project:
        skill.setSkillPoints(skill.getSkillPoints() + projectRequirement.getMembers());

        projectRequirementRepository.save(projectRequirement);
    }


    public void updateRequirement(Integer id, ProjectRequirement projectRequirement){
        // check from id
        ProjectRequirement oldRequirement = projectRequirementRepository.findProjectRequirementById(id);

        // check if project exist
        Project project = projectRepository.findProjectById(projectRequirement.getProjectId());

        // check if skill exist
        Skill skill = skillRepository.findSkillById(projectRequirement.getSkillId());


        if(oldRequirement == null){
            throw new ApiException("requirement id not found");
        }
        if(project == null){
            throw new ApiException("project not found");
        }
        if(skill == null){
            throw new ApiException("skill not found");
        }

        String status = project.getStatus();
        if(status.equalsIgnoreCase("end") || status.equalsIgnoreCase("start")){
            throw new ApiException("you can't add requirement to this project right now");
        }

        // calculate the point of skill:
        Integer oldReq = oldRequirement.getMembers();
        Integer newReq = projectRequirement.getMembers();

        if(oldReq.equals(newReq)){
            skill.setSkillPoints(skill.getSkillPoints());
        }
        else if (newReq > oldReq) {
            Integer differencePoints = (newReq - oldReq);
            skill.setSkillPoints(skill.getSkillPoints() + differencePoints);
            skillRepository.save(skill);
        }
        else{
            Integer differencePoints = (newReq - oldReq);
            skill.setSkillPoints(skill.getSkillPoints() + (differencePoints));
            skillRepository.save(skill);
        }


        oldRequirement.setSkillId(projectRequirement.getSkillId());
        oldRequirement.setProjectId(projectRequirement.getProjectId());
        oldRequirement.setMembers(projectRequirement.getMembers());

        projectRequirementRepository.save(oldRequirement);

    }


    public void deleteRequirement(Integer id){
        // check from id
        ProjectRequirement oldRequirement = projectRequirementRepository.findProjectRequirementById(id);

        if(oldRequirement == null){
            throw new ApiException("requirement id not found");
        }

        projectRequirementRepository.delete(oldRequirement);
    }


    /// 9th extra endpoint, owner project can add requirement to project
    public void addRequirementByOwner(ProjectRequirement projectReq, Integer ownerId){

        // 1- check if project exist:
        Project project = projectRepository.findProjectById(projectReq.getProjectId());
        if(project == null){
            throw new ApiException("project not found");
        }

        // 2- check if owner id combatable:
        if(!project.getOwner_id().equals(ownerId)){
            throw new ApiException("owner id not match project owner id");
        }

        // 3- check if skill id exist:
        Skill skill = skillRepository.findSkillById(projectReq.getSkillId());
        if(skill == null){
            throw new ApiException("skill not found");
        }

        // 4- member of requirement should be >=1
        if(projectReq.getMembers() <1){
            throw new ApiException("minimum member of each requirement should be 1");
        }

        String status = project.getStatus();
        if(status.equalsIgnoreCase("end") || status.equalsIgnoreCase("start")){
            throw new ApiException("you can't add requirement to this project right now, project could started or ended");
        }

        // increase the point of skill that needed in this project:
        skill.setSkillPoints(skill.getSkillPoints() + projectReq.getMembers());

        projectRequirementRepository.save(projectReq);


    }

}
