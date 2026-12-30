package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * Player Skill Profile Entity
 */
@Data
@TableName("player_skill_profile")
public class PlayerSkillProfile {
    
    @TableId
    private String id;
    
    private String playerId;
    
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