package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Member;

import java.time.LocalDate;

/**
 * 会员展示VO
 */
@Data
public class MemberVO {
    
    private String id;
    
    private String name;
    
    private String avatar;
    
    private String roleName;
    
    private String roleId;
    
    private LocalDate dateOfBirth;
    
    private String sruNumber;
    
    private String email;
    
    public static MemberVO fromMember(Member member, String roleName, String roleId) {
        MemberVO vo = new MemberVO();
        vo.setId(member.getId());
        vo.setName(member.getName());
        vo.setAvatar(member.getAvatar());
        vo.setRoleName(roleName);
        vo.setRoleId(roleId);
        vo.setDateOfBirth(member.getDateOfBirth());
        vo.setSruNumber(member.getSruNumber());
        vo.setEmail(member.getEmail());
        return vo;
    }
} 