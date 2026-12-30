package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.entity.Team;

import java.time.LocalDate;
import java.util.List;

@Data
public class CoachVO {
    // Basic information
    private String id;
    private String userName;
    private String name;
    private String avatar;
    private String address;
    private String postcode;
    private String sruNumber;
    private LocalDate dateOfBirth;
    private String telNumber;
    private String mobileNumber;
    private String email;
    
    // Teams coached
    private List<TeamInfo> teams;
    
    @Data
    public static class TeamInfo {
        private String id;
        private String teamName;
        private String logo;
        private LocalDate createDate;

        public static TeamInfo fromTeam(Team team) {
            if (team == null) {
                return null;
            }
            TeamInfo teamInfo = new TeamInfo();
            teamInfo.setId(String.valueOf(team.getId()));
            teamInfo.setTeamName(team.getTeamName());
            teamInfo.setLogo(team.getLogo());
            teamInfo.setCreateDate(team.getCreateDate());
            return teamInfo;
        }
    }
    
    public static CoachVO fromMember(Member member) {
        CoachVO vo = new CoachVO();
        vo.setId(member.getId());
        vo.setUserName(member.getUserName());
        vo.setName(member.getName());
        vo.setAvatar(member.getAvatar());
        vo.setAddress(member.getAddress());
        vo.setPostcode(member.getPostcode());
        vo.setSruNumber(member.getSruNumber());
        vo.setDateOfBirth(member.getDateOfBirth());
        vo.setTelNumber(member.getTelNumber());
        vo.setMobileNumber(member.getMobileNumber());
        vo.setEmail(member.getEmail());
        return vo;
    }
} 