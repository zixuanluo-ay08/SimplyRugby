package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * Member Role Association Entity
 */
@Data
@TableName("member_role")
public class MemberRole {
    
    @TableId
    private String id;
    
    private String memberId;
    
    private String roleId;
} 