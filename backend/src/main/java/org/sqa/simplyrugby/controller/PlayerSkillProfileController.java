package org.sqa.simplyrugby.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.sqa.simplyrugby.common.Result;
import org.sqa.simplyrugby.entity.PlayerSkillProfile;
import org.sqa.simplyrugby.service.PlayerSkillProfileService;
import org.sqa.simplyrugby.service.PlayerService;
import org.sqa.simplyrugby.entity.Player;
import org.sqa.simplyrugby.exception.ApiException;
import org.sqa.simplyrugby.util.SnowflakeIdGenerator;

/**
 * Player Skill Profile Management Interface
 */
@RestController
@RequestMapping("/player-skill-profile")
@RequiredArgsConstructor
public class PlayerSkillProfileController {

    private final PlayerSkillProfileService playerSkillProfileService;
    private final PlayerService playerService;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    /**
     * Add player skill profile
     */
    @PostMapping
    public Result<PlayerSkillProfile> save(@RequestBody PlayerSkillProfile profile) {
        profile.setId(String.valueOf(snowflakeIdGenerator.nextId()));
        playerSkillProfileService.save(profile);
        return Result.success(profile);
    }

    /**
     * Update player skill profile, create new profile if not exists
     * @param memberId Member ID
     * @param profile Skill profile information
     * @return Updated or created skill profile
     */
    @PutMapping("/member/{memberId}")
    public Result<PlayerSkillProfile> updatePlayerSkills(
            @PathVariable String memberId,
            @RequestBody PlayerSkillProfile profile) {
        // 1. Get player information by memberId
        Player player = playerService.lambdaQuery()
                .eq(Player::getMemberId, memberId)
                .one();
        
        if (player == null) {
            return Result.failed("Player information not found");
        }
        
        // 2. Set playerId
        profile.setPlayerId(player.getId());
        
        // 3. Check if skill profile exists
        PlayerSkillProfile existingProfile = playerSkillProfileService.getByPlayerId(player.getId());
        
        boolean isNewProfile = false;
        if (existingProfile != null) {
            // If exists, use existing ID for update
            profile.setId(existingProfile.getId());
            System.out.println("Updating player skill profile, Player ID: " + player.getId());
        } else {
            // If not exists, create new profile with snowflake ID
            profile.setId(String.valueOf(snowflakeIdGenerator.nextId()));
            isNewProfile = true;
            System.out.println("Creating new player skill profile, Player ID: " + player.getId());
        }
        
        // 4. Update or create skill profile
        boolean success = playerSkillProfileService.saveOrUpdate(profile);
        
        if (success) {
            return Result.success(profile);
        } else {
            return Result.failed(isNewProfile ? "Failed to create skill profile" : "Failed to update skill profile");
        }
    }

    /**
     * Get skill profile by member ID
     */
    @GetMapping("/member/{memberId}")
    public Result<PlayerSkillProfile> getByMemberId(@PathVariable String memberId) {
        // 1. Get player information by memberId
        Player player = playerService.lambdaQuery()
                .eq(Player::getMemberId, memberId)
                .one();
        
        if (player == null) {
            return Result.failed("Player information not found");
        }
        
        // 2. Get skill profile by playerId
        return Result.success(playerSkillProfileService.getByPlayerId(player.getId()));
    }
} 