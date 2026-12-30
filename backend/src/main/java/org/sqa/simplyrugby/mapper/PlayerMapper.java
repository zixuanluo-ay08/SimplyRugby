package org.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.sqa.simplyrugby.entity.Player;
import org.apache.ibatis.annotations.Mapper;

/**
 * Player Mapper Interface
 */
@Mapper
public interface PlayerMapper extends BaseMapper<Player> {
} 