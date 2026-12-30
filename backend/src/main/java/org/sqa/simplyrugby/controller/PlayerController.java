package org.sqa.simplyrugby.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.sqa.simplyrugby.common.Result;
import org.sqa.simplyrugby.entity.Player;
import org.sqa.simplyrugby.service.PlayerService;
import org.sqa.simplyrugby.vo.PlayerDetailVO;
import org.sqa.simplyrugby.vo.PlayerVO;

import java.util.List;

/**
 * Player Management Interface
 */
@RestController
@RequestMapping("/player")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    /**
     * Get random player list
     */
    @GetMapping("/random")
    public Result<List<PlayerVO>> getRandomPlayers(@RequestParam(defaultValue = "3") int count) {
        return Result.success(playerService.getRandomPlayers(count));
    }

    /**
     * Get all player detailed information
     * @param condition Search condition (fuzzy search by name, team, position)
     */
    @GetMapping("/list")
    public Result<List<PlayerDetailVO>> getAllPlayers(@RequestParam(required = false) String condition) {
        return Result.success(playerService.getAllPlayersDetail(condition));
    }

    /**
     * Get player detailed information
     * @param id Player ID (Member ID)
     * @return Player detailed information, including basic info, guardian info, medical info, team and coach info, skill info, etc.
     */
    @GetMapping("detail/{id}")
    public Result<PlayerDetailVO> getPlayerDetail(@PathVariable String id) {
        return Result.success(playerService.getPlayerDetail(id));
    }

    /**
     * Add player
     */
    @PostMapping
    public Result<Player> save(@RequestBody Player player) {
        playerService.save(player);
        return Result.success(player);
    }

    /**
     * Update player
     */
    @PutMapping
    public Result<Player> update(@RequestBody Player player) {
        playerService.updateById(player);
        return Result.success(player);
    }

    /**
     * Delete player
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        playerService.removeById(id);
        return Result.success();
    }
} 