package org.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.sqa.simplyrugby.entity.PlayerSkillProfile;
import java.util.List;

/**
 * Player skill profile service interface
 */
public interface PlayerSkillProfileService extends IService<PlayerSkillProfile> {
    
    /**
     * Get skill profile by player ID
     */
    PlayerSkillProfile getByPlayerId(String playerId);
    
    /**
     * Update player skill profile
     */
    boolean updateByPlayerId(PlayerSkillProfile profile);

    /**
     * Get skill profile list by player IDs
     */
    List<PlayerSkillProfile> listByPlayerIds(List<String> playerIds);
} 