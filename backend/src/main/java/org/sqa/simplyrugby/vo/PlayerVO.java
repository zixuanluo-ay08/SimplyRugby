package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Player;
import org.sqa.simplyrugby.entity.PlayerSkillProfile;

/**
 * 球员展示VO
 */
@Data
public class PlayerVO {
    
    private String id;
    
    private String name;
    
    private String position;
    
    private String teamName;
    
    private String avatar;
    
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
    
    public static PlayerVO fromPlayer(Player player, String name, String teamName, String avatar, PlayerSkillProfile skills) {
        PlayerVO vo = new PlayerVO();
        vo.setId(player.getId());
        vo.setName(name);
        vo.setPosition(player.getPosition());
        vo.setTeamName(teamName);
        vo.setAvatar(avatar);
        
        if (skills != null) {
            // Passing
            vo.setPassingStandard(skills.getPassingStandard());
            vo.setPassingStandardComment(skills.getPassingStandardComment());
            vo.setPassingSpin(skills.getPassingSpin());
            vo.setPassingSpinComment(skills.getPassingSpinComment());
            vo.setPassingPop(skills.getPassingPop());
            vo.setPassingPopComment(skills.getPassingPopComment());
            
            // Tackling
            vo.setTacklingFront(skills.getTacklingFront());
            vo.setTacklingFrontComment(skills.getTacklingFrontComment());
            vo.setTacklingRear(skills.getTacklingRear());
            vo.setTacklingRearComment(skills.getTacklingRearComment());
            vo.setTacklingSide(skills.getTacklingSide());
            vo.setTacklingSideComment(skills.getTacklingSideComment());
            vo.setTacklingScrabble(skills.getTacklingScrabble());
            vo.setTacklingScrabbleComment(skills.getTacklingScrabbleComment());
            
            // Kicking
            vo.setKickingDrop(skills.getKickingDrop());
            vo.setKickingDropComment(skills.getKickingDropComment());
            vo.setKickingPunt(skills.getKickingPunt());
            vo.setKickingPuntComment(skills.getKickingPuntComment());
            vo.setKickingGrubber(skills.getKickingGrubber());
            vo.setKickingGrubberComment(skills.getKickingGrubberComment());
            vo.setKickingGoal(skills.getKickingGoal());
            vo.setKickingGoalComment(skills.getKickingGoalComment());
        }
        
        return vo;
    }
} 