package org.sqa.simplyrugby.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.sqa.simplyrugby.common.Result;
import org.sqa.simplyrugby.dto.MatchQueryDTO;
import org.sqa.simplyrugby.entity.Match;
import org.sqa.simplyrugby.service.MatchService;
import org.sqa.simplyrugby.vo.MatchListVO;
import org.sqa.simplyrugby.vo.MatchVO;
import org.sqa.simplyrugby.util.SnowflakeIdGenerator;

import java.util.List;

/**
 * Match Management Interface
 */
@RestController
@RequestMapping("/match")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    /**
     * Add a match
     * @param match Match information (ID not required, will be auto-generated)
     * @return Created match information
     */
    @PostMapping
    public Result<Match> save(@RequestBody Match match) {
        // 1. Parameter validation
        if (match.getTeamId() == null || match.getTeamId().trim().isEmpty()) {
            return Result.failed("Home team ID cannot be empty");
        }
        if (match.getOpponentTeamId() == null || match.getOpponentTeamId().trim().isEmpty()) {
            return Result.failed("Away team ID cannot be empty");
        }
        if (match.getDateOfMatch() == null) {
            return Result.failed("Match date cannot be empty");
        }
        if (match.getLocation() == null || match.getLocation().trim().isEmpty()) {
            return Result.failed("Match location cannot be empty");
        }
        
        // 2. Generate ID using snowflake algorithm
        match.setId(String.valueOf(snowflakeIdGenerator.nextId()));
        
        // 3. Save match information
        matchService.save(match);
        return Result.success(match);
    }

    /**
     * Update match
     * @param match Match information (must include ID)
     * @return Updated match information
     */
    @PutMapping
    public Result<Match> update(@RequestBody Match match) {
        // 1. Parameter validation
        if (match.getId() == null || match.getId().trim().isEmpty()) {
            return Result.failed("Match ID cannot be empty");
        }
        if (match.getTeamId() == null || match.getTeamId().trim().isEmpty()) {
            return Result.failed("Home team ID cannot be empty");
        }
        if (match.getOpponentTeamId() == null || match.getOpponentTeamId().trim().isEmpty()) {
            return Result.failed("Away team ID cannot be empty");
        }
        if (match.getDateOfMatch() == null) {
            return Result.failed("Match date cannot be empty");
        }
        if (match.getLocation() == null || match.getLocation().trim().isEmpty()) {
            return Result.failed("Match location cannot be empty");
        }
        
        // 2. Check if match exists
        Match existingMatch = matchService.getById(match.getId());
        if (existingMatch == null) {
            return Result.failed("Match does not exist");
        }
        
        // 3. Update match information
        matchService.updateById(match);
        return Result.success(match);
    }

    /**
     * Delete match
     * @param id Match ID
     * @return Delete result
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        // 1. Parameter validation
        if (id == null || id.trim().isEmpty()) {
            return Result.failed("Match ID cannot be empty");
        }
        
        // 2. Check if match exists
        Match match = matchService.getById(id);
        if (match == null) {
            return Result.failed("Match does not exist");
        }
        
        // 3. Delete match
        matchService.removeById(id);
        return Result.success();
    }

    /**
     * Query match by ID (including team information)
     */
    @GetMapping("/{id}")
    public Result<MatchVO> getById(@PathVariable String id) {
        return Result.success(matchService.getMatchDetail(id));
    }

    /**
     * Query all matches for a team (including team information)
     */
    @GetMapping("/team/{teamId}")
    public Result<List<MatchVO>> listByTeam(@PathVariable String teamId) {
        return Result.success(matchService.listMatchesByTeam(teamId));
    }

    /**
     * Query all matches (including team information)
     */
    @GetMapping("/list")
    public Result<List<MatchVO>> list() {
        return Result.success(matchService.listMatchesWithTeams());
    }

    /**
     * Paginated query for match information
     */
    @GetMapping("/page")
    public Result<Page<MatchVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            MatchQueryDTO queryDTO) {
        Page<Match> page = new Page<>(current, size);
        return Result.success(matchService.pageMatches(page, queryDTO));
    }

    /**
     * Get match list
     * @param teamName Team name (optional, for filtering by team name)
     */
    @GetMapping("/basic-list")
    public Result<List<MatchListVO>> listMatches(@RequestParam(required = false) String teamName) {
        return Result.success(matchService.listMatches(teamName));
    }

    /**
     * Get paginated basic match information list
     * @param pageNum Page number (starts from 1)
     * @param pageSize Items per page
     * @param teamName Team name (optional, for filtering by team name)
     */
    @GetMapping("/basic-page")
    public Result<Page<MatchListVO>> pageBasicMatches(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String teamName) {
        return Result.success(matchService.pageBasicMatches(pageNum, pageSize, teamName));
    }
} 