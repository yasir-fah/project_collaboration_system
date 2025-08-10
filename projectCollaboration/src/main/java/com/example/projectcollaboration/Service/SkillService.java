package com.example.projectcollaboration.Service;

import com.example.projectcollaboration.Api.ApiException;
import com.example.projectcollaboration.Model.Skill;
import com.example.projectcollaboration.Repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SkillService {

    private final SkillRepository skillRepository;

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }


    public void addSkill(Skill skill) {

        if (skillRepository.existsByNameIgnoreCase(skill.getName())) {
            throw new ApiException("skill name already exists");
        }
        skillRepository.save(skill);
    }

    public void updateSkill(Integer id, Skill skill) {
        Skill oldSkill = skillRepository.findSkillById(id);
        if (oldSkill == null) {
            throw new ApiException("skill id not found");
        }

        String newName = skill.getName();
        if (newName != null && !newName.equalsIgnoreCase(oldSkill.getName())) {
            // keep it unique
            if (skillRepository.existsByNameIgnoreCase(newName)) {
                throw new ApiException("skill name already exists");
            }
            oldSkill.setName(newName);
            oldSkill.setSkillPoints(skill.getSkillPoints());
        }

        skillRepository.save(oldSkill);
    }

    public void deleteSkill(Integer id) {
        Skill oldSkill = skillRepository.findSkillById(id);
        if (oldSkill == null) {
            throw new ApiException("skill id not found");
        }
        skillRepository.delete(oldSkill);
    }


    /// 3rd extra endpoint, this endpoint show the most demand skills in the website:
    /// this endpoint done by add <skillPoints> attribute to " model.skill.java "
    public List<Skill> getMostDemandSkills(){
        return skillRepository.findAllByOrderBySkillPointsDesc();
    }

}

