package com.example.projectcollaboration.Repository;

import com.example.projectcollaboration.Model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill,Integer> {

    Skill findSkillById(Integer id);

    boolean existsByNameIgnoreCase(String name);

    List<Skill> findAllByOrderBySkillPointsDesc();
}
