package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.entity.Player;
import org.sqa.simplyrugby.entity.PlayerSkillProfile;
import org.sqa.simplyrugby.entity.Team;

import java.time.LocalDate;

@Data
public class PlayerDetailVO {
    // 基本信息
    private String id;
    private String name;
    private String avatar;
    private String sruNumber;
    private LocalDate dateOfBirth;
    private String telNumber;
    private String mobileNumber;
    private String email;
    private String address;
    private String postcode;
    private String position;
    
    // 监护人信息
    private GuardianInfo guardian1;
    private GuardianInfo guardian2;
    
    // 医疗信息
    private MedicalInfo medicalInfo;
    
    // 所属球队信息
    private TeamInfo team;
    
    // 技能信息
    private SkillInfo skillInfo;
    
    @Data
    public static class GuardianInfo {
        private String name;
        private String relationship;
        private String address;
        private String tel;
    }
    
    @Data
    public static class MedicalInfo {
        private String doctorName;
        private String doctorTel;
        private String doctorAddress;
        private String knownHealthIssues;
    }
    
    @Data
    public static class TeamInfo {
        private String id;
        private String teamName;
        private String logo;
        private CoachInfo coach;
    }
    
    @Data
    public static class CoachInfo {
        private String id;
        private String name;
        private String avatar;
        private String telNumber;
        private String email;
    }
    
    @Data
    public static class SkillInfo {
        // 传球技能
        private Integer standardPass;
        private String standardPassComment;
        private Integer spinPass;
        private String spinPassComment;
        private Integer popPass;
        private String popPassComment;
        
        // 铲球技能
        private Integer frontTackle;
        private String frontTackleComment;
        private Integer rearTackle;
        private String rearTackleComment;
        private Integer sideTackle;
        private String sideTackleComment;
        private Integer scrabbleTackle;
        private String scrabbleTackleComment;
        
        // 踢球技能
        private Integer dropKick;
        private String dropKickComment;
        private Integer puntKick;
        private String puntKickComment;
        private Integer grubberKick;
        private String grubberKickComment;
        private Integer goalKick;
        private String goalKickComment;
    }
    
    public static PlayerDetailVO fromEntities(Member member, Player player, Team team, Member coach, PlayerSkillProfile skillProfile) {
        PlayerDetailVO vo = new PlayerDetailVO();
        
        // 设置基本信息
        vo.setId(member.getId());
        vo.setName(member.getName());
        vo.setAvatar(member.getAvatar());
        vo.setSruNumber(member.getSruNumber());
        vo.setDateOfBirth(member.getDateOfBirth());
        vo.setTelNumber(member.getTelNumber());
        vo.setMobileNumber(member.getMobileNumber());
        vo.setEmail(member.getEmail());
        vo.setAddress(member.getAddress());
        vo.setPostcode(member.getPostcode());
        vo.setPosition(player.getPosition());
        
        // 设置监护人1信息
        if (player.getGuardian1Name() != null) {
            GuardianInfo guardian1 = new GuardianInfo();
            guardian1.setName(player.getGuardian1Name());
            guardian1.setRelationship(player.getGuardian1Relationship());
            guardian1.setAddress(player.getGuardian1Address());
            guardian1.setTel(player.getGuardian1Tel());
            vo.setGuardian1(guardian1);
        }
        
        // 设置监护人2信息
        if (player.getGuardian2Name() != null) {
            GuardianInfo guardian2 = new GuardianInfo();
            guardian2.setName(player.getGuardian2Name());
            guardian2.setRelationship(player.getGuardian2Relationship());
            guardian2.setAddress(player.getGuardian2Address());
            guardian2.setTel(player.getGuardian2Tel());
            vo.setGuardian2(guardian2);
        }
        
        // 设置医疗信息
        MedicalInfo medicalInfo = new MedicalInfo();
        medicalInfo.setDoctorName(player.getDoctorName());
        medicalInfo.setDoctorTel(player.getDoctorTel());
        medicalInfo.setDoctorAddress(player.getDoctorAddress());
        medicalInfo.setKnownHealthIssues(player.getKnownHealthIssues());
        vo.setMedicalInfo(medicalInfo);
        
        // 设置球队信息
        if (team != null) {
            TeamInfo teamInfo = new TeamInfo();
            teamInfo.setId(team.getId());
            teamInfo.setTeamName(team.getTeamName());
            teamInfo.setLogo(team.getLogo());
            
            // 设置教练信息
            if (coach != null) {
                CoachInfo coachInfo = new CoachInfo();
                coachInfo.setId(coach.getId());
                coachInfo.setName(coach.getName());
                coachInfo.setAvatar(coach.getAvatar());
                coachInfo.setTelNumber(coach.getTelNumber());
                coachInfo.setEmail(coach.getEmail());
                teamInfo.setCoach(coachInfo);
            }
            
            vo.setTeam(teamInfo);
        }
        
        // 设置技能信息
        if (skillProfile != null) {
            SkillInfo skillInfo = new SkillInfo();
            // 传球技能
            skillInfo.setStandardPass(skillProfile.getPassingStandard());
            skillInfo.setStandardPassComment(skillProfile.getPassingStandardComment());
            skillInfo.setSpinPass(skillProfile.getPassingSpin());
            skillInfo.setSpinPassComment(skillProfile.getPassingSpinComment());
            skillInfo.setPopPass(skillProfile.getPassingPop());
            skillInfo.setPopPassComment(skillProfile.getPassingPopComment());
            
            // 铲球技能
            skillInfo.setFrontTackle(skillProfile.getTacklingFront());
            skillInfo.setFrontTackleComment(skillProfile.getTacklingFrontComment());
            skillInfo.setRearTackle(skillProfile.getTacklingRear());
            skillInfo.setRearTackleComment(skillProfile.getTacklingRearComment());
            skillInfo.setSideTackle(skillProfile.getTacklingSide());
            skillInfo.setSideTackleComment(skillProfile.getTacklingSideComment());
            skillInfo.setScrabbleTackle(skillProfile.getTacklingScrabble());
            skillInfo.setScrabbleTackleComment(skillProfile.getTacklingScrabbleComment());
            
            // 踢球技能
            skillInfo.setDropKick(skillProfile.getKickingDrop());
            skillInfo.setDropKickComment(skillProfile.getKickingDropComment());
            skillInfo.setPuntKick(skillProfile.getKickingPunt());
            skillInfo.setPuntKickComment(skillProfile.getKickingPuntComment());
            skillInfo.setGrubberKick(skillProfile.getKickingGrubber());
            skillInfo.setGrubberKickComment(skillProfile.getKickingGrubberComment());
            skillInfo.setGoalKick(skillProfile.getKickingGoal());
            skillInfo.setGoalKickComment(skillProfile.getKickingGoalComment());
            
            vo.setSkillInfo(skillInfo);
        }
        
        return vo;
    }
} 