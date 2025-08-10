package com.example.projectcollaboration.Repository;

import com.example.projectcollaboration.Model.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Integer> {

    TeamMember findTeamMemberById(Integer id);

//    @Query("select tm from TeamMember tm where tm.id=:hostId and tm.role='host'")
//    TeamMember giveTeamMemberByIdAndHost(Integer hostId);
//
//    @Query("select tm from TeamMember tm where tm.id=:memberId and tm.role='member'")
//    TeamMember giveTeamMemberByIdAndMember(Integer memberId);

    @Query("select tm from TeamMember tm where tm.enrollmentId=:enrId")
    TeamMember giveMeTeamMemberByEnrollmentId(Integer enrId);
}
