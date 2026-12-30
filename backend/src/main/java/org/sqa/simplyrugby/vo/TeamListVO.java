package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.entity.Team;

import java.time.LocalDate;
import java.util.List;

@Data
public class TeamListVO {
    // Basic team information
    private String id;
    private String teamName;
    private String logo;
    private LocalDate createDate;
    
    // Coach information
    private CoachInfo coach;
    
    // Player list
    private List<PlayerInfo> players;
    
    @Data
    public static class CoachInfo {
        private String id;
        private String name;
        private String avatar;
        private String telNumber;
        private String email;
    }
    
    @Data
    public static class PlayerInfo {
        private String id;
        private String name;
        private String avatar;
        private String position;  // This field will be set externally
        private LocalDate dateOfBirth;
        private String sruNumber;
    }
    
    public static TeamListVO fromTeam(Team team) {
        TeamListVO vo = new TeamListVO();
        vo.setId(team.getId());
        vo.setTeamName(team.getTeamName());
        vo.setLogo(team.getLogo());
        vo.setCreateDate(team.getCreateDate());
        return vo;
    }
    
    public static CoachInfo fromCoach(Member coach) {
        CoachInfo coachInfo = new CoachInfo();
        coachInfo.setId(coach.getId());
        coachInfo.setName(coach.getName());
        coachInfo.setAvatar(coach.getAvatar());
        coachInfo.setTelNumber(coach.getTelNumber());
        coachInfo.setEmail(coach.getEmail());
        return coachInfo;
    }
    
    public static PlayerInfo fromPlayer(Member player) {
        PlayerInfo playerInfo = new PlayerInfo();
        playerInfo.setId(player.getId());
        playerInfo.setName(player.getName());
        playerInfo.setAvatar(player.getAvatar());
        playerInfo.setDateOfBirth(player.getDateOfBirth());
        playerInfo.setSruNumber(player.getSruNumber());
        // position field will be set externally
        return playerInfo;
    }
} 