package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.sqa.simplyrugby.dto.MatchQueryDTO;
import org.sqa.simplyrugby.entity.Match;
import org.sqa.simplyrugby.entity.Team;
import org.sqa.simplyrugby.mapper.MatchMapper;
import org.sqa.simplyrugby.service.MatchService;
import org.sqa.simplyrugby.service.TeamService;
import org.sqa.simplyrugby.vo.MatchListVO;
import org.sqa.simplyrugby.vo.MatchVO;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl extends ServiceImpl<MatchMapper, Match> implements MatchService {

    private final TeamService teamService;

    @Override
    public MatchVO getMatchDetail(String id) {
        // Get match information
        Match match = this.getById(id);
        if (match == null) {
            return null;
        }
        
        // Convert to VO and fill in team information
        return convertToVO(match);
    }

    @Override
    public List<MatchVO> listMatchesByTeam(String teamId) {
        // Query all matches for this team
        LambdaQueryWrapper<Match> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Match::getTeamId, teamId)
                   .orderByDesc(Match::getDateOfMatch);
        List<Match> matches = this.list(queryWrapper);
        
        // Convert to VO and fill in team information
        return convertToVOList(matches);
    }

    @Override
    public List<MatchVO> listMatchesWithTeams() {
        // Query all matches
        LambdaQueryWrapper<Match> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Match::getDateOfMatch);
        List<Match> matches = this.list(queryWrapper);
        
        // Convert to VO and fill in team information
        return convertToVOList(matches);
    }

    @Override
    public Page<MatchVO> pageMatches(Page<Match> page, MatchQueryDTO queryDTO) {
        // Build query conditions
        LambdaQueryWrapper<Match> queryWrapper = new LambdaQueryWrapper<>();
        
        // Add query conditions
        if (queryDTO != null) {
            // Team ID query
            if (StringUtils.hasText(queryDTO.getTeamId())) {
                queryWrapper.eq(Match::getTeamId, queryDTO.getTeamId());
            }
            
            // Date range query
            if (queryDTO.getStartDate() != null) {
                queryWrapper.ge(Match::getDateOfMatch, queryDTO.getStartDate());
            }
            if (queryDTO.getEndDate() != null) {
                queryWrapper.le(Match::getDateOfMatch, queryDTO.getEndDate());
            }
            
            // Match result query
            if (StringUtils.hasText(queryDTO.getResult())) {
                queryWrapper.eq(Match::getResult, queryDTO.getResult());
            }
            
            // Match venue query
            if (StringUtils.hasText(queryDTO.getVenue())) {
                queryWrapper.like(Match::getVenue, queryDTO.getVenue());
            }
        }
        
        // Sort by match date in descending order
        queryWrapper.orderByDesc(Match::getDateOfMatch);
        
        // Execute paginated query
        Page<Match> matchPage = this.page(page, queryWrapper);
        
        // Convert to VO
        Page<MatchVO> voPage = new Page<>();
        BeanUtils.copyProperties(matchPage, voPage, "records");
        
        // Convert records and fill in team information
        List<MatchVO> voList = convertToVOList(matchPage.getRecords());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    public List<MatchListVO> listMatches(String teamName) {
        // 1. 如果提供了球队名称，先查询符合条件的球队ID
        final List<String> teamIds;
        if (StringUtils.hasText(teamName)) {
            LambdaQueryWrapper<Team> teamWrapper = new LambdaQueryWrapper<>();
            teamWrapper.like(Team::getTeamName, teamName);
            List<Team> teams = teamService.list(teamWrapper);
            if (teams.isEmpty()) {
                return Collections.emptyList();
            }
            teamIds = teams.stream()
                    .map(Team::getId)
                    .collect(Collectors.toList());
        } else {
            teamIds = null;
        }

        // 2. 构建比赛查询条件
        LambdaQueryWrapper<Match> matchWrapper = new LambdaQueryWrapper<>();
        if (teamIds != null) {
            matchWrapper.and(w -> w
                    .in(Match::getTeamId, teamIds)
                    .or()
                    .in(Match::getOpponentTeamId, teamIds)
            );
        }
        matchWrapper.orderByDesc(Match::getDateOfMatch);

        // 3. 查询比赛信息
        List<Match> matches = list(matchWrapper);
        if (matches.isEmpty()) {
            return Collections.emptyList();
        }

        // 4. 收集所有涉及的球队ID
        Set<String> allTeamIds = matches.stream()
                .flatMap(match -> Stream.of(match.getTeamId(), match.getOpponentTeamId()))
                .collect(Collectors.toSet());

        // 5. 批量查询球队信息
        Map<String, Team> teamMap = teamService.listByIds(allTeamIds)
                .stream()
                .collect(Collectors.toMap(Team::getId, team -> team));

        // 6. 组装VO并返回
        return matches.stream()
                .map(match -> {
                    Team team = teamMap.get(match.getTeamId());
                    Team opponentTeam = teamMap.get(match.getOpponentTeamId());
                    if (team == null || opponentTeam == null) {
                        return null;
                    }
                    return MatchListVO.fromMatch(match, team, opponentTeam);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public Page<MatchListVO> pageBasicMatches(Integer pageNum, Integer pageSize, String teamName) {
        // 1. 如果提供了球队名称，先查询符合条件的球队ID
        final List<String> teamIds;
        if (StringUtils.hasText(teamName)) {
            LambdaQueryWrapper<Team> teamWrapper = new LambdaQueryWrapper<>();
            teamWrapper.like(Team::getTeamName, teamName);
            List<Team> teams = teamService.list(teamWrapper);
            if (teams.isEmpty()) {
                return new Page<>();
            }
            teamIds = teams.stream()
                    .map(Team::getId)
                    .collect(Collectors.toList());
        } else {
            teamIds = null;
        }

        // 2. 构建比赛查询条件
        LambdaQueryWrapper<Match> matchWrapper = new LambdaQueryWrapper<>();
        if (teamIds != null) {
            matchWrapper.and(w -> w
                    .in(Match::getTeamId, teamIds)
                    .or()
                    .in(Match::getOpponentTeamId, teamIds)
            );
        }
        matchWrapper.orderByDesc(Match::getDateOfMatch);

        // 3. 执行分页查询
        Page<Match> matchPage = new Page<>(pageNum, pageSize);
        matchPage = page(matchPage, matchWrapper);

        // 4. 如果没有数据，直接返回空分页
        if (matchPage.getRecords().isEmpty()) {
            return new Page<MatchListVO>().setRecords(Collections.emptyList());
        }

        // 5. 收集所有涉及的球队ID
        Set<String> allTeamIds = matchPage.getRecords().stream()
                .flatMap(match -> Stream.of(match.getTeamId(), match.getOpponentTeamId()))
                .collect(Collectors.toSet());

        // 6. 批量查询球队信息
        Map<String, Team> teamMap = teamService.listByIds(allTeamIds)
                .stream()
                .collect(Collectors.toMap(Team::getId, team -> team));

        // 7. 转换为VO
        List<MatchListVO> voList = matchPage.getRecords().stream()
                .map(match -> {
                    Team team = teamMap.get(match.getTeamId());
                    Team opponentTeam = teamMap.get(match.getOpponentTeamId());
                    if (team == null || opponentTeam == null) {
                        return null;
                    }
                    return MatchListVO.fromMatch(match, team, opponentTeam);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 8. 构建返回结果
        Page<MatchListVO> voPage = new Page<>();
        voPage.setRecords(voList);
        voPage.setTotal(matchPage.getTotal());
        voPage.setCurrent(matchPage.getCurrent());
        voPage.setSize(matchPage.getSize());
        
        return voPage;
    }

    /**
     * 将Match转换为MatchVO，并填充球队信息
     */
    private MatchVO convertToVO(Match match) {
        MatchVO vo = new MatchVO();
        BeanUtils.copyProperties(match, vo);
        
        // 获取并设置主队信息
        Team team = teamService.getById(match.getTeamId());
        vo.setTeam(team);
        
        // 获取并设置对手队伍信息
        Team opponentTeam = teamService.getById(match.getOpponentTeamId());
        vo.setOpponentTeam(opponentTeam);
        
        return vo;
    }

    /**
     * 批量转换Match列表为MatchVO列表，并填充球队信息
     */
    private List<MatchVO> convertToVOList(List<Match> matches) {
        if (matches == null || matches.isEmpty()) {
            return List.of();
        }
        
        // 收集所有涉及的球队ID
        List<String> teamIds = matches.stream()
                .flatMap(match -> List.of(match.getTeamId(), match.getOpponentTeamId()).stream())
                .distinct()
                .collect(Collectors.toList());
        
        // 批量查询球队信息
        List<Team> teams = teamService.listByIds(teamIds);
        Map<String, Team> teamMap = teams.stream()
                .collect(Collectors.toMap(Team::getId, team -> team));
        
        // 转换为VO并填充球队信息
        return matches.stream().map(match -> {
            MatchVO vo = new MatchVO();
            BeanUtils.copyProperties(match, vo);
            vo.setTeam(teamMap.get(match.getTeamId()));
            vo.setOpponentTeam(teamMap.get(match.getOpponentTeamId()));
            return vo;
        }).collect(Collectors.toList());
    }
} 