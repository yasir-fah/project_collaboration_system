package com.example.projectcollaboration.Repository;

import com.example.projectcollaboration.Model.ProjectRequirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRequirementRepository extends JpaRepository<ProjectRequirement,Integer> {
    ProjectRequirement findProjectRequirementById(Integer id);

    // grab all requirement from 1 project
//    @Query("select r from ProjectRequirement r where r.projectId=:projectId")
//    List<ProjectRequirement> giveMeProjectRequirementByProjectId(Integer projectId);

    // go to project => check if skill_id needed => check if quantity >= 1
    @Query("select pr from ProjectRequirement pr where pr.projectId=:projId and pr.skillId=:skillId and pr.members>=1 ")
    ProjectRequirement giveMeProjectIdAndSkillId(Integer projId, Integer skillId);

    @Query("select pr from ProjectRequirement pr where pr.projectId=:projId and pr.skillId=:skillId and pr.members>=0 ")
    ProjectRequirement giveMeProjectIdAndSkillIdAndMembers(Integer projId, Integer skillId);
}
