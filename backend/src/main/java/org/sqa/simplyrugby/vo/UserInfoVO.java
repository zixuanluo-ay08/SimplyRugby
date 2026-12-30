package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.entity.Player;
import org.sqa.simplyrugby.entity.Role;

import java.time.LocalDate;

@Data
public class UserInfoVO {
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
    
    // Role information
    private String roleId;
    private String roleName;
    
    // Player specific information (only available for Player Members)
    private PlayerInfo playerInfo;
    
    @Data
    public static class PlayerInfo {
        private String id;
        private String position;
        private String teamId;
        private String teamName;
        private String guardian1Name;
        private String guardian1Relationship;
        private String guardian1Address;
        private String guardian1Tel;
        private String guardian2Name;
        private String guardian2Relationship;
        private String guardian2Address;
        private String guardian2Tel;
        private String doctorName;
        private String doctorTel;
        private String doctorAddress;
        private String knownHealthIssues;
    }
    
    public static UserInfoVO fromEntities(Member member, Role role, Player player, String teamName) {
        UserInfoVO vo = new UserInfoVO();
        // Set basic information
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
        
        // Set role information
        vo.setRoleId(role.getId());
        vo.setRoleName(role.getRoleName());
        
        // If Player Member, set player information
        if (player != null) {
            PlayerInfo playerInfo = new PlayerInfo();
            playerInfo.setId(player.getId());
            playerInfo.setPosition(player.getPosition());
            playerInfo.setTeamId(player.getTeamId());
            playerInfo.setTeamName(teamName);
            playerInfo.setGuardian1Name(player.getGuardian1Name());
            playerInfo.setGuardian1Relationship(player.getGuardian1Relationship());
            playerInfo.setGuardian1Address(player.getGuardian1Address());
            playerInfo.setGuardian1Tel(player.getGuardian1Tel());
            playerInfo.setGuardian2Name(player.getGuardian2Name());
            playerInfo.setGuardian2Relationship(player.getGuardian2Relationship());
            playerInfo.setGuardian2Address(player.getGuardian2Address());
            playerInfo.setGuardian2Tel(player.getGuardian2Tel());
            playerInfo.setDoctorName(player.getDoctorName());
            playerInfo.setDoctorTel(player.getDoctorTel());
            playerInfo.setDoctorAddress(player.getDoctorAddress());
            playerInfo.setKnownHealthIssues(player.getKnownHealthIssues());
            vo.setPlayerInfo(playerInfo);
        }
        
        return vo;
    }
} 