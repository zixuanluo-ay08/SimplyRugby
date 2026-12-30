package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.sqa.simplyrugby.entity.PlayerSkillProfile;
import org.sqa.simplyrugby.mapper.PlayerSkillProfileMapper;
import org.sqa.simplyrugby.service.PlayerSkillProfileService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Player Skill Profile Service Implementation Class
 */
@Service
public class PlayerSkillProfileServiceImpl extends ServiceImpl<PlayerSkillProfileMapper, PlayerSkillProfile> implements PlayerSkillProfileService {

    @Override
    public PlayerSkillProfile getByPlayerId(String playerId) {
        LambdaQueryWrapper<PlayerSkillProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerSkillProfile::getPlayerId, playerId);
        return getOne(wrapper);
    }

    @Override
    public boolean updateByPlayerId(PlayerSkillProfile profile) {
        LambdaQueryWrapper<PlayerSkillProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerSkillProfile::getPlayerId, profile.getPlayerId());
        return update(profile, wrapper);
    }

    @Override
    public List<PlayerSkillProfile> listByPlayerIds(List<String> playerIds) {
        if (playerIds == null || playerIds.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<PlayerSkillProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PlayerSkillProfile::getPlayerId, playerIds);
        return list(wrapper);
    }
} 