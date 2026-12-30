package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Team;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Match information VO, containing related team information
 */
@Data
public class MatchVO {
    
    private String id;
    
    private String teamId;
    
    private Team team;  // Home team information
    
    private String opponentTeamId;
    
    private Team opponentTeam;  // Opponent team information
    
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