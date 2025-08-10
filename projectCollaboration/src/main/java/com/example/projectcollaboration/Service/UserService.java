package com.example.projectcollaboration.Service;

import com.example.projectcollaboration.Api.ApiException;
import com.example.projectcollaboration.Model.GeoLocation;
import com.example.projectcollaboration.Model.Project;
import com.example.projectcollaboration.Model.User;
import com.example.projectcollaboration.Model.dto.CreateUserRequest;
import com.example.projectcollaboration.Model.dto.NearbyProjectResponse;
import com.example.projectcollaboration.Repository.ProjectRepository;
import com.example.projectcollaboration.Repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.AbstractMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final GeocodingService geocodingService;
    private final ProjectRepository projectRepository;
    private final DistanceService distanceService;

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    @Transactional
    public void addUser(CreateUserRequest req){

        // 1) Geocode
        GeocodeResult g = geocodingService.geocodeCityDistrict(
                req.city(), req.district(), req.countryCode()
        );

        // 2) Build location
        GeoLocation loc = new GeoLocation();
        loc.setLatitude(g.lat());
        loc.setLongitude(g.lon());
        loc.setCity(g.city());
        loc.setDistrict(g.district());
        loc.setRegion(g.region());
        loc.setCountryCode(g.countryCode());
        loc.setLocationName(g.label());
        loc.setPlaceId(g.placeId());

        // 3) Build user
        User u = new User();
        u.setUsername(req.username());
        u.setEmail(req.email());
        u.setPassword(req.password());
        u.setBio(req.bio());
        u.setHomeLocation(loc);
        u.setDefaultSearchRadiusKm(
                req.defaultSearchRadiusKm() == null ? 25 : req.defaultSearchRadiusKm()
        );

        userRepository.save(u);
    }

    public void updateUser(Integer id, User user){
        User oldUser = userRepository.findUserById(id);

        if(oldUser == null){
            throw new ApiException("user id not found");
        }

        oldUser.setUsername(user.getUsername());
        oldUser.setEmail(user.getEmail());
        oldUser.setPassword(user.getPassword());
        oldUser.setBio(user.getBio());
//        oldUser.setAvailability(user.getAvailability());

        userRepository.save(oldUser);
    }

    public void deleteUser(Integer id){
        User oldUser = userRepository.findUserById(id);

        if(oldUser == null){
            throw new ApiException("user id not found");
        }

        userRepository.delete(oldUser);
    }


    /// 5th extra endpoint:
    public List<User> getHigherPoint(){
        return userRepository.findAllByOrderByUserPointsDesc();
    }


    /// 14th extra endpoint:
    @Transactional()
    public List<NearbyProjectResponse> getNearbyProjects(Integer userId, Double radiusKm) {
        User user = userRepository.findUserById(userId);
        if(user == null){
            throw new ApiException("user id not found");
        }


        var origin = user.getHomeLocation();
        double uLat = origin.getLatitude();
        double uLon = origin.getLongitude();

        // Default radius: user's preference or 25 km
        double r = (radiusKm == null) ? user.getDefaultSearchRadiusKm() : radiusKm.doubleValue();

        // Fetch all projects
        List<Project> allProjects = projectRepository.findAll();

        // Compute distance, filter, sort, map
        return allProjects.stream()
                .filter(p -> p.getLocation() != null) // skip projects without location
                .map(p -> {
                    double d = distanceService.km(
                            uLat, uLon,
                            p.getLocation().getLatitude(),
                            p.getLocation().getLongitude()
                    );
                    return new AbstractMap.SimpleEntry<>(p, d);
                })
                .filter(e -> e.getValue() <= r)
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .map(e -> {
                    Project p = e.getKey();
                    var loc = p.getLocation();
                    return new NearbyProjectResponse(
                            p.getId(),
                            p.getOwner_id(),
                            p.getTitle(),
                            p.getDescription(),
                            p.getStatus(),
                            p.getDeadline(),
                            p.getStartAt(),
                            loc.getCity(),
                            loc.getDistrict(),
                            loc.getLatitude(),
                            loc.getLongitude(),
                            Math.round(e.getValue() * 100.0) / 100.0 // round to 2 dp
                    );
                })
                .toList();
    }



}

