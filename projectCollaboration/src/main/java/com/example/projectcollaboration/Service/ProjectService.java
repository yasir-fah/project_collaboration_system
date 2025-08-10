package com.example.projectcollaboration.Service;

import com.example.projectcollaboration.Api.ApiException;
import com.example.projectcollaboration.Model.*;
import com.example.projectcollaboration.Model.dto.CreateProjectRequest;
import com.example.projectcollaboration.Repository.ProjectRepository;
import com.example.projectcollaboration.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    private final TeamService teamService;
    private final TeamMemberService teamMemberService;
    private final EnrollmentService enrollmentService;
    private final GeocodingService geocodingService;

    public List<Project> getAllProjects(){
        return projectRepository.findAll();
    }


    public void addProject(Project project){
        User user = userRepository.findUserById(project.getOwner_id());

        if(user == null){
            throw new ApiException("user not found");
        }

        projectRepository.save(project);

        ///  create a team whenever project created:
        Team team = new Team();
        team.setProjectId(project.getId());
        team.setName("team"+ project.getTitle());
        teamService.addTeam(team);
    }

    public void updateProject(Integer id, Project project){

        Project oldProject = projectRepository.findProjectById(id);
        User user = userRepository.findUserById(project.getOwner_id());

        if(oldProject == null){
            throw new ApiException("project not found");
        }

        if(user == null){
            throw new ApiException("user not found");
        }

        oldProject.setOwner_id(project.getOwner_id());
        oldProject.setTitle(project.getTitle());
        oldProject.setDescription(project.getDescription());
        oldProject.setStatus(project.getStatus());
        oldProject.setDeadline(project.getDeadline());
        oldProject.setStartAt(project.getStartAt());

        projectRepository.save(oldProject);
    }

    public void deleteProject(Integer id){
        Project oldProject = projectRepository.findProjectById(id);

        if(oldProject == null){
            throw new ApiException("project not found");
        }

        projectRepository.delete(oldProject);
    }


    /// add project by user himself:
    public void userAddProject(CreateProjectRequest req, Integer userId) {

        // 1) Check if owner exists
        User owner = userRepository.findUserById(userId);
        if (owner == null) {
            throw new ApiException("user id not found");
        }

        // 2) Make sure request ownerId matches logged-in userId
        if (!req.owner_id().equals(userId)) {
            throw new ApiException("owner id not belong to user id");
        }

        // 3) Geocode location from city + district
        GeocodeResult g = geocodingService.geocodeCityDistrict(
                req.city(),
                req.district(),
                req.countryCode()
        );

        GeoLocation loc = new GeoLocation();
        loc.setLatitude(g.lat());
        loc.setLongitude(g.lon());
        loc.setCity(g.city());
        loc.setDistrict(g.district());
        loc.setRegion(g.region());
        loc.setCountryCode(g.countryCode());
        loc.setLocationName(g.label());
        loc.setPlaceId(g.placeId());

        // 4) Build Project entity
        Project project = new Project();
        project.setOwner_id(userId);
        project.setTitle(req.title());
        project.setDescription(req.description());
        project.setStatus(req.status());
        project.setDeadline(req.deadline());
        project.setStartAt(req.startAt());
        project.setLocation(loc);

        // 5) Save project
        projectRepository.save(project);

        // 6) Create a team whenever project is created
        Team team = new Team();
        team.setProjectId(project.getId());
        team.setName("team" + project.getTitle());
        teamService.addTeam(team);

        // 7) Assign enrollment for owner
        Enrollment ownerEnr = new Enrollment();
        ownerEnr.setStatus("owner");
        ownerEnr.setProjectId(project.getId());
        ownerEnr.setUserId(userId);
        ownerEnr.setSkillId(0); // owner doesn't need specific skill
        enrollmentService.ownerEnrollment(ownerEnr);

        // 8) Make the owner a member of the team directly
        TeamMember ownerMember = new TeamMember();
        ownerMember.setEnrollmentId(ownerEnr.getId());
        ownerMember.setTeamId(team.getId());
        teamMemberService.addTeamMember(ownerMember);
    }


}
