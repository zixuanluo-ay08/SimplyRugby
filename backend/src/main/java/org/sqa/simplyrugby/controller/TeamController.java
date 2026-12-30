package org.sqa.simplyrugby.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.sqa.simplyrugby.common.Result;
import org.sqa.simplyrugby.entity.Team;
import org.sqa.simplyrugby.service.TeamService;
import org.sqa.simplyrugby.vo.TeamListVO;
import org.sqa.simplyrugby.vo.TeamSummaryVO;
import org.sqa.simplyrugby.vo.MemberVO;
import org.sqa.simplyrugby.dto.TeamMemberAddDTO;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.service.MemberService;
import org.sqa.simplyrugby.entity.TeamMember;
import org.sqa.simplyrugby.service.TeamMemberService;

import java.util.List;

/**
 * Team Management Interface
 */
@RestController
@RequestMapping("/team")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    private final MemberService memberService;
    private final TeamMemberService teamMemberService;

    /**
     * Create team
     * @param team Team information (teamName required, logo and coachId optional)
     * @return Created team information (including auto-generated ID)
     */
    @PostMapping
    public Result<Team> save(@RequestBody Team team) {
        teamService.save(team);
        return Result.success(team);
    }

    /**
     * Update team
     */
    @PutMapping
    public Result<Team> update(@RequestBody Team team) {
        teamService.updateById(team);
        return Result.success(team);
    }

    /**
     * Delete team and its player associations
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        // Verify if team exists
        Team team = teamService.getById(id);
        if (team == null) {
            return Result.failed("Team does not exist");
        }
        
        // Delete team-player associations
        teamMemberService.remove(
            new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getTeamId, id)
        );
        
        // Delete team
        teamService.removeById(id);
        
        return Result.success();
    }

    /**
     * Query team by ID
     */
    @GetMapping("/{id}")
    public Result<Team> getById(@PathVariable String id) {
        return Result.success(teamService.getById(id));
    }

    /**
     * Get team list
     * @param condition Search condition (optional, for searching team name)
     * @return Team list, including team info, coach info and player list
     */
    @GetMapping("/list")
    public Result<List<TeamListVO>> getTeamList(@RequestParam(required = false) String condition) {
        List<TeamListVO> teams = teamService.getTeamList(condition);
        return Result.success(teams);
    }

    /**
     * Get paginated team summary list
     * @param condition Search condition (optional, for searching team name or coach name)
     * @param pageNum Current page number (starts from 1)
     * @param pageSize Items per page
     * @return Paginated team summary list, including basic team info, member count and coach info
     */
    @GetMapping("/summary")
    public Result<Page<TeamSummaryVO>> getTeamSummaryList(
            @RequestParam(required = false) String condition,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<TeamSummaryVO> page = teamService.getTeamSummaryList(condition, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * Update team coach
     * @param teamId Team ID
     * @param coachId Coach ID
     * @return Update result
     */
    @PutMapping("/{teamId}/coach/{coachId}")
    public Result<Void> updateCoach(@PathVariable String teamId, @PathVariable String coachId) {
        boolean success = teamService.updateCoach(teamId, coachId);
        return success ? Result.success() : Result.failed("Update failed, please confirm both team and coach exist and roles are correct");
    }

    /**
     * Get list of all players without a team
     * @return Player list with basic information
     */
    @GetMapping("/no-team-players")
    public Result<List<MemberVO>> getPlayersWithoutTeam() {
        return Result.success(teamService.getPlayersWithoutTeam());
    }

    /**
     * Batch add players to team
     * @param addDTO Request parameters, including team ID and player ID list
     * @return Add result
     */
    @PostMapping("/batch-add-members")
    public Result<Void> batchAddMembers(@RequestBody TeamMemberAddDTO addDTO) {
        boolean success = teamService.batchAddMembers(addDTO);
        return success ? Result.success() : Result.failed("Add failed, please confirm team and player information is correct");
    }

    /**
     * Get all player information for a team
     * @param teamId Team ID
     * @return Player information list
     */
    @GetMapping("/{teamId}/members")
    public Result<List<MemberVO>> getTeamMembers(@PathVariable String teamId) {
        return Result.success(teamService.getTeamMembers(teamId));
    }

    /**
     * Remove player-team association
     * @param teamId Team ID
     * @param memberId Member ID
     * @return Operation result
     */
    @DeleteMapping("/{teamId}/member/{memberId}")
    public Result<Void> removeMember(
            @PathVariable String teamId,
            @PathVariable String memberId) {
        // Verify if team exists
        Team team = teamService.getById(teamId);
        if (team == null) {
            return Result.failed("Team does not exist");
        }
        
        // Verify if member exists
        Member member = memberService.getById(memberId);
        if (member == null) {
            return Result.failed("Member does not exist");
        }
        
        // Verify if association exists
        TeamMember teamMember = teamMemberService.getOne(
            new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getTeamId, teamId)
                .eq(TeamMember::getMemberId, memberId)
        );
        
        if (teamMember == null) {
            return Result.failed("This player is not a member of this team");
        }
        
        // Delete association
        boolean success = teamMemberService.remove(
            new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getTeamId, teamId)
                .eq(TeamMember::getMemberId, memberId)
        );
        
        return success ? Result.success() : Result.failed("Failed to remove player");
    }
} 