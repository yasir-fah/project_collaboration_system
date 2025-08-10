package com.example.projectcollaboration.Repository;

import com.example.projectcollaboration.Model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team,Integer> {
    Team findTeamByName(String name);

    Team findTeamById(Integer id);
}
