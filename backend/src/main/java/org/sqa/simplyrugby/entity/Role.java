package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * Role Entity
 */
@Data
@TableName("role")
public class Role {
    
    @TableId
    private String id;
    
    private String roleName;
    
    private String description;
} 