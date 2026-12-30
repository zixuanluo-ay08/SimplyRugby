package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Match Entity
 */
@Data
@TableName("`match`")
public class Match {
    
    @TableId
    private String id;
    
    private String teamId;
    
    private String opponentTeamId;
    
    private String location;  // home, away
    
    private String venue;    // Match venue
    
    private LocalDate dateOfMatch;
    
    private LocalTime koTime;
    
    private String result;  // Won, Lost, Drew
    
    private String score;
    
    private String firstHalf;
    
    private Integer firstHalfPointsFor;
    
    private Integer firstHalfPointsAgainst;
    
    private String firstHalfOpponent;  // First half opponent description
    
    private String secondHalf;
    
    private Integer secondHalfPointsFor;
    
    private Integer secondHalfPointsAgainst;
    
    private String secondHalfOpponent;  // Second half opponent description
} 