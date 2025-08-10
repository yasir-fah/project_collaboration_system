package com.example.projectcollaboration.Service;

import com.example.projectcollaboration.Api.ApiException;
import com.example.projectcollaboration.Model.Project;
import com.example.projectcollaboration.Model.Team;
import com.example.projectcollaboration.Repository.ProjectRepository;
import com.example.projectcollaboration.Repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final TeamRepository teamRepository;
    private final ProjectRepository projectRepository;

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public void addTeam (Team team){

        // check if project exist:
        Project project = projectRepository.findProjectById(team.getProjectId());
        if(project == null){
            throw new ApiException("project not exist");
        }

        // check if team name unique:
        Team teamDuplicate = teamRepository.findTeamByName(team.getName());
        if(teamDuplicate != null){
            throw new ApiException("team name taken before");
        }

        teamRepository.save(team);
    }

    public void updateTeam(Integer id, Team team) {

        // check if team exists
        Team oldTeam = teamRepository.findTeamById(id);
        if (oldTeam == null) {
            throw new ApiException("team not found");
        }

        // check if project exists
        Project project = projectRepository.findProjectById(team.getProjectId());
        if (project == null) {
            throw new ApiException("project not exist");
        }

        // check if team name is unique
        Team teamDuplicate = teamRepository.findTeamByName(team.getName());
        if (teamDuplicate != null && !teamDuplicate.getId().equals(id)) {
            throw new ApiException("team name taken before");
        }


        // update fields
        oldTeam.setName(team.getName());
        oldTeam.setProjectId(team.getProjectId());

        teamRepository.save(oldTeam);
    }

    public void deleteTeam(Integer id) {

        // check if team exists
        Team oldTeam = teamRepository.findTeamById(id);
        if (oldTeam == null) {
            throw new ApiException("team not found");
        }

        teamRepository.delete(oldTeam);
    }



}
