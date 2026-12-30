package org.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.sqa.simplyrugby.entity.Team;
import org.sqa.simplyrugby.vo.TeamListVO;
import org.sqa.simplyrugby.vo.TeamSummaryVO;
import org.sqa.simplyrugby.vo.MemberVO;
import java.util.List;
import org.sqa.simplyrugby.dto.TeamMemberAddDTO;

public interface TeamService extends IService<Team> {
    /**
     * Get team list
     * @param condition Search condition (team name)
     * @return Team list
     */
    List<TeamListVO> getTeamList(String condition);

    /**
     * Get team summary list (paginated)
     * @param condition Search condition (optional, used to search team name or coach name)
     * @param pageNum Current page number (starting from 1)
     * @param pageSize Page size
     * @return Team summary list paginated results, including team basic information, member count, and coach information
     */
    Page<TeamSummaryVO> getTeamSummaryList(String condition, Integer pageNum, Integer pageSize);

    /**
     * Update team coach
     * @param teamId Team ID
     * @param coachId Coach ID
     * @return Whether update is successful
     */
    boolean updateCoach(String teamId, String coachId);

    /**
     * Get all players without a team
     * @return Player list, including basic information
     */
    List<MemberVO> getPlayersWithoutTeam();

    /**
     * Batch add players to a team
     * @param addDTO Request parameters, including team ID and player ID list
     * @return Add result
     */
    boolean batchAddMembers(TeamMemberAddDTO addDTO);

    /**
     * Get all players of a team
     * @param teamId Team ID
     * @return Player information list
     */
    List<MemberVO> getTeamMembers(String teamId);
} 