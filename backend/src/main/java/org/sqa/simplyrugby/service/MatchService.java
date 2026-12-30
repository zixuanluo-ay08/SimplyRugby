package org.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.sqa.simplyrugby.dto.MatchQueryDTO;
import org.sqa.simplyrugby.entity.Match;
import org.sqa.simplyrugby.vo.MatchVO;
import org.sqa.simplyrugby.vo.MatchListVO;

import java.util.List;

public interface MatchService extends IService<Match> {
    
    /**
     * Get match details, including team information
     */
    MatchVO getMatchDetail(String id);
    
    /**
     * Get all matches for a team, including team information
     */
    List<MatchVO> listMatchesByTeam(String teamId);
    
    /**
     * Get all matches, including team information
     */
    List<MatchVO> listMatchesWithTeams();

    /**
     * Page query match information
     */
    Page<MatchVO> pageMatches(Page<Match> page, MatchQueryDTO queryDTO);

    /**
     * Get match list
     * @param teamName Team name (optional, used to filter by team name)
     * @return Match list
     */
    List<MatchListVO> listMatches(String teamName);

    /**
     * Page get basic match information list
     * @param pageNum Page number (starting from 1)
     * @param pageSize Page size
     * @param teamName Team name (optional, used to filter by team name)
     * @return Paginated results
     */
    Page<MatchListVO> pageBasicMatches(Integer pageNum, Integer pageSize, String teamName);
} 