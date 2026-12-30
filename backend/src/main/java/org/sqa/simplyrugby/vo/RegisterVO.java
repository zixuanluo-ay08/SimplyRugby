package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Member;

@Data
public class RegisterVO {
    private String id;
    private String userName;
    private String name;
    private String roleName;
    
    public static RegisterVO fromMember(Member member, String roleName) {
        RegisterVO vo = new RegisterVO();
        vo.setId(member.getId());
        vo.setUserName(member.getUserName());
        vo.setName(member.getName());
        vo.setRoleName(roleName);
        return vo;
    }
} 