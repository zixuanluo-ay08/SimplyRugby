package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.*;
import java.time.LocalDate;

@Data
public class MemberDetailVO {
    // 基本信息
    private String id;
    private String userName;
    private String password;
    private String name;
    private String address;
    private String postcode;
    private String sruNumber;
    private LocalDate dateOfBirth;
    private String telNumber;
    private String mobileNumber;
    private String email;
    private String avatar;
    private String roleName;
    
    // Player相关信息（如果是Player Member）
    private PlayerInfo playerInfo;
    
    @Data
    public static class PlayerInfo {
        private String id;
        private String position;
        // Guardian 1
        private String guardian1Name;
        private String guardian1Relationship;
        private String guardian1Address;
        private String guardian1Tel;
        // Guardian 2
        private String guardian2Name;
        private String guardian2Relationship;
        private String guardian2Address;
        private String guardian2Tel;
        // Doctor
        private String doctorName;
        private String doctorTel;
        private String doctorAddress;
        private String knownHealthIssues;
        private TeamInfo team;
        private SkillInfo skills;
    }
    
    @Data
    public static class TeamInfo {
        private String id;
        private String teamName;
        private String coachName;
    }
    
    @Data
    public static class SkillInfo {
        // Passing
        private Integer passingStandard;
        private String passingStandardComment;
        private Integer passingSpin;
        private String passingSpinComment;
        private Integer passingPop;
        private String passingPopComment;
        
        // Tackling
        private Integer tacklingFront;
        private String tacklingFrontComment;
        private Integer tacklingRear;
        private String tacklingRearComment;
        private Integer tacklingSide;
        private String tacklingSideComment;
        private Integer tacklingScrabble;
        private String tacklingScrabbleComment;
        
        // Kicking
        private Integer kickingDrop;
        private String kickingDropComment;
        private Integer kickingPunt;
        private String kickingPuntComment;
        private Integer kickingGrubber;
        private String kickingGrubberComment;
        private Integer kickingGoal;
        private String kickingGoalComment;
    }
    
    public static MemberDetailVO fromEntities(Member member, String roleName, Player player, Team team, Member coach, PlayerSkillProfile skills) {
        MemberDetailVO vo = new MemberDetailVO();
        // 设置基本信息
        vo.setId(member.getId());
        vo.setUserName(member.getUserName());
        vo.setPassword(member.getPassword());
        vo.setName(member.getName());
        vo.setAddress(member.getAddress());
        vo.setPostcode(member.getPostcode());
        vo.setSruNumber(member.getSruNumber());
        vo.setDateOfBirth(member.getDateOfBirth());
        vo.setTelNumber(member.getTelNumber());
        vo.setMobileNumber(member.getMobileNumber());
        vo.setEmail(member.getEmail());
        vo.setAvatar(member.getAvatar());
        vo.setRoleName(roleName);
        
        // 如果是Player Member，设置player相关信息
        if (player != null) {
            PlayerInfo playerInfo = new PlayerInfo();
            playerInfo.setId(player.getId());
            playerInfo.setPosition(player.getPosition());
            // Guardian 1
            playerInfo.setGuardian1Name(player.getGuardian1Name());
            playerInfo.setGuardian1Relationship(player.getGuardian1Relationship());
            playerInfo.setGuardian1Address(player.getGuardian1Address());
            playerInfo.setGuardian1Tel(player.getGuardian1Tel());
            // Guardian 2
            playerInfo.setGuardian2Name(player.getGuardian2Name());
            playerInfo.setGuardian2Relationship(player.getGuardian2Relationship());
            playerInfo.setGuardian2Address(player.getGuardian2Address());
            playerInfo.setGuardian2Tel(player.getGuardian2Tel());
            // Doctor
            playerInfo.setDoctorName(player.getDoctorName());
            playerInfo.setDoctorTel(player.getDoctorTel());
            playerInfo.setDoctorAddress(player.getDoctorAddress());
            playerInfo.setKnownHealthIssues(player.getKnownHealthIssues());
            
            // 设置球队信息
            if (team != null) {
                TeamInfo teamInfo = new TeamInfo();
                teamInfo.setId(team.getId());
                teamInfo.setTeamName(team.getTeamName());
                if (coach != null) {
                    teamInfo.setCoachName(coach.getName());
                }
                playerInfo.setTeam(teamInfo);
            }
            
            // 设置技能信息
            if (skills != null) {
                SkillInfo skillInfo = new SkillInfo();
                // Passing
                skillInfo.setPassingStandard(skills.getPassingStandard());
                skillInfo.setPassingStandardComment(skills.getPassingStandardComment());
                skillInfo.setPassingSpin(skills.getPassingSpin());
                skillInfo.setPassingSpinComment(skills.getPassingSpinComment());
                skillInfo.setPassingPop(skills.getPassingPop());
                skillInfo.setPassingPopComment(skills.getPassingPopComment());
                
                // Tackling
                skillInfo.setTacklingFront(skills.getTacklingFront());
                skillInfo.setTacklingFrontComment(skills.getTacklingFrontComment());
                skillInfo.setTacklingRear(skills.getTacklingRear());
                skillInfo.setTacklingRearComment(skills.getTacklingRearComment());
                skillInfo.setTacklingSide(skills.getTacklingSide());
                skillInfo.setTacklingSideComment(skills.getTacklingSideComment());
                skillInfo.setTacklingScrabble(skills.getTacklingScrabble());
                skillInfo.setTacklingScrabbleComment(skills.getTacklingScrabbleComment());
                
                // Kicking
                skillInfo.setKickingDrop(skills.getKickingDrop());
                skillInfo.setKickingDropComment(skills.getKickingDropComment());
                skillInfo.setKickingPunt(skills.getKickingPunt());
                skillInfo.setKickingPuntComment(skills.getKickingPuntComment());
                skillInfo.setKickingGrubber(skills.getKickingGrubber());
                skillInfo.setKickingGrubberComment(skills.getKickingGrubberComment());
                skillInfo.setKickingGoal(skills.getKickingGoal());
                skillInfo.setKickingGoalComment(skills.getKickingGoalComment());
                
                playerInfo.setSkills(skillInfo);
            }
            
            vo.setPlayerInfo(playerInfo);
        }
        
        return vo;
    }
} 