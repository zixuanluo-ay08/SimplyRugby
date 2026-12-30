package org.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.sqa.simplyrugby.entity.Player;
import org.sqa.simplyrugby.vo.PlayerDetailVO;
import org.sqa.simplyrugby.vo.PlayerVO;

import java.util.List;

/**
 * Player service interface
 */
public interface PlayerService extends IService<Player> {
    
    /**
     * Get random player list
     */
    List<PlayerVO> getRandomPlayers(int count);

    /**
     * Get all player detailed information
     *
     * @param condition Search condition (can be fuzzy searched by name, team, and position)
     * @return Player detailed information list
     */
    List<PlayerDetailVO> getAllPlayersDetail(String condition);

    /**
     * Get player detailed information
     * @param memberId Member ID
     * @return Player detailed information, including basic information, guardian information, medical information, team and coach information, and skill information
     */
    PlayerDetailVO getPlayerDetail(String memberId);
} 