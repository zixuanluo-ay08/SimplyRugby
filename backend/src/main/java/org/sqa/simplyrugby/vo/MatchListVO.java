package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Match;
import org.sqa.simplyrugby.entity.Team;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class MatchListVO {
    private String id;
    
    // 主队信息
    private String teamId;
    private String teamName;
    private String teamLogo;
    
    // 客队信息
    private String opponentTeamId;
    private String opponentTeamName;
    private String opponentTeamLogo;
    
    // 比赛信息
    private String location;  // home, away
    private String venue;
    private LocalDate dateOfMatch;
    private LocalTime koTime;
    private String score;
    
    public static MatchListVO fromMatch(Match match, Team team, Team opponentTeam) {
        MatchListVO vo = new MatchListVO();
        vo.setId(match.getId());
        
        // 设置主队信息
        vo.setTeamId(team.getId());
        vo.setTeamName(team.getTeamName());
        vo.setTeamLogo(team.getLogo());
        
        // 设置客队信息
        vo.setOpponentTeamId(opponentTeam.getId());
        vo.setOpponentTeamName(opponentTeam.getTeamName());
        vo.setOpponentTeamLogo(opponentTeam.getLogo());
        
        // 设置比赛信息
        vo.setLocation(match.getLocation());
        vo.setVenue(match.getVenue());
        vo.setDateOfMatch(match.getDateOfMatch());
        vo.setKoTime(match.getKoTime());
        vo.setScore(match.getScore());
        
        return vo;
    }
} 