package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * Team Entity
 */
@Data
@TableName("team")
public class Team {
    
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    
    private String teamName;
    
    private String coachId;
    
    @TableField(exist = false)
    private String coachName;  // Temporary field, not mapped to database
    
    private String logo;

    private LocalDate createDate;  // Team creation date
} 