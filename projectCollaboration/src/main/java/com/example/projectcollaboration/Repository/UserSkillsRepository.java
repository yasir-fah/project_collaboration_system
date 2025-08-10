package com.example.projectcollaboration.Repository;

import com.example.projectcollaboration.Model.UserSkills;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSkillsRepository extends JpaRepository<UserSkills,Integer> {
    UserSkills findUserSkillById(Integer id);

    boolean existsByUserIdAndSkillId(Integer userId, Integer skillId);

    // check if user has certain skill or not:
    @Query("select u from UserSkills u where u.userId=?1 and u.skillId=?2")
    UserSkills giveMeByUserIdAndSkillId(Integer userId, Integer skillId);

    @Query("select us from UserSkills us where us.skillId=:skillId")
    List<UserSkills> giveMeUserSkillsBySkillId(Integer skillId);
}
