package com.example.projectcollaboration.Service;

import com.example.projectcollaboration.Api.ApiException;
import com.example.projectcollaboration.Model.Skill;
import com.example.projectcollaboration.Model.User;
import com.example.projectcollaboration.Model.UserSkills;
import com.example.projectcollaboration.Repository.SkillRepository;
import com.example.projectcollaboration.Repository.UserRepository;
import com.example.projectcollaboration.Repository.UserSkillsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserSkillsService {

    private final UserSkillsRepository userSkillsRepository;

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public List<UserSkills> getAllUserSkills() {
        return userSkillsRepository.findAll();
    }

    public void addUserSkill(UserSkills userSkill) {

        User user = userRepository.findUserById(userSkill.getUserId());
        if (user == null) {
            throw new ApiException("user not found");
        }

        Skill skill = skillRepository.findSkillById(userSkill.getSkillId());
        if (skill == null) {
            throw new ApiException("skill not found");
        }

        if (userSkillsRepository.existsByUserIdAndSkillId(userSkill.getUserId(), userSkill.getSkillId())) {
            throw new ApiException("user already has this skill");
        }

        userSkillsRepository.save(userSkill);
    }

    public void updateUserSkill(Integer id, UserSkills userSkill) {
        UserSkills old = userSkillsRepository.findUserSkillById(id);
        if (old == null) {
            throw new ApiException("user Skill not found");
        }

        User user = userRepository.findUserById(userSkill.getUserId());
        if (user == null) {
            throw new ApiException("user not found");
        }

        Skill skill = skillRepository.findSkillById(userSkill.getSkillId());
        if (skill == null) {
            throw new ApiException("skill not found");
        }

        old.setUserId(userSkill.getUserId());
        old.setSkillId(userSkill.getSkillId());

        userSkillsRepository.save(old);
    }

    public void deleteUserSkill(Integer id) {
        UserSkills old = userSkillsRepository.findUserSkillById(id);
        if (old == null) {
            throw new ApiException("user Skill not found");
        }
        userSkillsRepository.delete(old);
    }


    /// 10th extra endpoint:
    public List<UserSkills> findUserWithSkill(Integer skillId){
         List<UserSkills> userSkills = userSkillsRepository.giveMeUserSkillsBySkillId(skillId);

         return userSkills;
    }
}
