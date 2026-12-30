package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * Player Entity
 */
@Data
@TableName("player")
public class Player {
    
    @TableId
    private String id;
    
    private String memberId;
    
    private String teamId;
    
    private String position;
    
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