package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * Role Function Association Entity
 */
@Data
@TableName("role_function")
public class RoleFunction {
    
    @TableId
    private String id;
    
    private String roleId;
    
    private String functionId;
} 