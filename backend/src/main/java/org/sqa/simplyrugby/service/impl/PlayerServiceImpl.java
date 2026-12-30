package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.entity.Player;
import org.sqa.simplyrugby.entity.PlayerSkillProfile;
import org.sqa.simplyrugby.entity.Team;
import org.sqa.simplyrugby.entity.TeamMember;
import org.sqa.simplyrugby.mapper.PlayerMapper;
import org.sqa.simplyrugby.mapper.PlayerSkillProfileMapper;
import org.sqa.simplyrugby.service.MemberService;
import org.sqa.simplyrugby.service.PlayerService;
import org.sqa.simplyrugby.service.PlayerSkillProfileService;
import org.sqa.simplyrugby.service.TeamService;
import org.sqa.simplyrugby.service.TeamMemberService;
import org.sqa.simplyrugby.vo.PlayerVO;
import org.sqa.simplyrugby.vo.PlayerDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.sqa.simplyrugby.exception.ApiException;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Objects;
import java.util.HashMap;
import java.util.Set;

/**
 * Player Service Implementation Class
 */
@Service
public class PlayerServiceImpl extends ServiceImpl<PlayerMapper, Player> implements PlayerService {

    private final MemberService memberService;
    private final TeamService teamService;
    private final PlayerSkillProfileService playerSkillProfileService;
    private final PlayerSkillProfileMapper skillProfileMapper;
    private final TeamMemberService teamMemberService;

    public PlayerServiceImpl(MemberService memberService, TeamService teamService, PlayerSkillProfileService playerSkillProfileService, PlayerSkillProfileMapper skillProfileMapper, TeamMemberService teamMemberService) {
        this.memberService = memberService;
        this.teamService = teamService;
        this.playerSkillProfileService = playerSkillProfileService;
        this.skillProfileMapper = skillProfileMapper;
        this.teamMemberService = teamMemberService;
    }

    @Override
    public List<PlayerVO> getRandomPlayers(int count) {
        // Get all players
        List<Player> players = list();
        
        if (players.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Randomly shuffle
        Collections.shuffle(players);
        
        // Get all related member IDs
        List<String> memberIds = players.stream()
                .limit(count)
                .map(Player::getMemberId)
                .collect(Collectors.toList());
                
        // Get all related member information
        final Map<String, Member> memberMap;
        if (!memberIds.isEmpty()) {
            List<Member> members = memberService.listByIds(memberIds);
            memberMap = members.stream()
                    .collect(Collectors.toMap(Member::getId, member -> member));
        } else {
            memberMap = new HashMap<>();
        }
        
        // Get all players' team association information
        final Map<String, String> memberTeamMap = new HashMap<>();
        List<TeamMember> teamMembers = teamMemberService.list(
            new LambdaQueryWrapper<TeamMember>()
                .in(TeamMember::getMemberId, memberIds)  // Query team_member table using member IDs
        );
        
        // Get all related team IDs
        Set<String> teamIds = teamMembers.stream()
                .map(TeamMember::getTeamId)  // Get team_id from team_member table
                .collect(Collectors.toSet());
        
        // Get all related team information
        Map<String, Team> teamMap = new HashMap<>();
        if (!teamIds.isEmpty()) {
            List<Team> teams = teamService.listByIds(teamIds);  // Query team table using team_ids
            Map<String, Team> tempMap = teams.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(
                            Team::getId,
                            team -> team,
                            (existing, replacement) -> existing
                    ));
            teamMap.putAll(tempMap);
        }
        
        // Build mapping from member ID to team ID
        teamMembers.forEach(tm -> memberTeamMap.put(tm.getMemberId(), tm.getTeamId()));
        
        // Get all related skill profiles
        List<String> playerIds = players.stream()
                .limit(count)
                .map(Player::getId)
                .collect(Collectors.toList());
                
        final Map<String, PlayerSkillProfile> skillProfileMap;
        if (!playerIds.isEmpty()) {
            List<PlayerSkillProfile> skillProfiles = playerSkillProfileService.listByPlayerIds(playerIds);
            skillProfileMap = skillProfiles.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(
                            PlayerSkillProfile::getPlayerId,
                            profile -> profile,
                            (existing, replacement) -> existing
                    ));
        } else {
            skillProfileMap = new HashMap<>();
        }
        
        // Take first count items and assemble results
        return players.stream()
                .limit(count)
                .map(player -> {
                    Member member = memberMap.get(player.getMemberId());
                    if (member == null) {
                        return null;  // Skip this player if member information not found
                    }
                    
                    String teamName = null;
                    String teamId = memberTeamMap.get(member.getId());  // Get team_id using member.id
                    if (teamId != null) {
                        Team team = teamMap.get(teamId);  // Get team information using team_id
                        if (team != null) {
                            teamName = team.getTeamName();
                        }
                    }
                    
                    PlayerSkillProfile skills = skillProfileMap.get(player.getId());
                    
                    return PlayerVO.fromPlayer(
                            player,
                            member.getName(),
                            teamName,
                            member.getAvatar(),
                            skills
                    );
                })
                .filter(Objects::nonNull)  // Filter out null results
                .collect(Collectors.toList());
    }

    @Override
    public List<PlayerDetailVO> getAllPlayersDetail(String condition) {
        // Build query conditions
        LambdaQueryWrapper<Player> playerWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(condition)) {
            // Get all member IDs matching the condition
            LambdaQueryWrapper<Member> memberWrapper = new LambdaQueryWrapper<>();
            memberWrapper.like(Member::getName, condition);
            List<String> memberIds = memberService.list(memberWrapper)
                    .stream()
                    .map(Member::getId)
                    .collect(Collectors.toList());
            
            // Get all team IDs matching the condition
            LambdaQueryWrapper<Team> teamWrapper = new LambdaQueryWrapper<>();
            teamWrapper.like(Team::getTeamName, condition);
            List<String> teamIds = teamService.list(teamWrapper)
                    .stream()
                    .map(Team::getId)
                    .collect(Collectors.toList());
            
            // Combine query conditions: member name OR field position
            boolean hasConditions = false;
            
            if (!memberIds.isEmpty()) {
                playerWrapper.in(Player::getMemberId, memberIds);
                hasConditions = true;
            }
            
            if (hasConditions) {
                playerWrapper.or();
            }
            playerWrapper.like(Player::getPosition, condition);
        }
        
        // Get all players matching the conditions
        List<Player> players = list(playerWrapper);
        
        if (players.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Get all related member IDs
        List<String> memberIds = players.stream()
                .map(Player::getMemberId)
                .collect(Collectors.toList());
        
        // Get all related member information
        final Map<String, Member> memberMap;
        if (!memberIds.isEmpty()) {
            List<Member> members = memberService.listByIds(memberIds);
            memberMap = members.stream()
                    .collect(Collectors.toMap(Member::getId, member -> member));
        } else {
            memberMap = new HashMap<>();
        }

        // Get all players' team association information
        Map<String, String> memberTeamMap = new HashMap<>();
        List<TeamMember> teamMembers = teamMemberService.list(
            new LambdaQueryWrapper<TeamMember>()
                .in(TeamMember::getMemberId, memberIds)  // Query team_member table using member IDs
        );
        
        // Get all related team IDs
        Set<String> teamIds = teamMembers.stream()
                .map(TeamMember::getTeamId)  // Get team_id from team_member table
                .collect(Collectors.toSet());
        
        // Get all related team information
        final Map<String, Team> teamMap = new HashMap<>();
        if (!teamIds.isEmpty()) {
            List<Team> teams = teamService.listByIds(teamIds);  // Query team table using team_ids
            
            // Get all coach member IDs
            List<String> coachIds = teams.stream()
                    .map(Team::getCoachId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            
            // Get all coach member information
            final Map<String, String> coachNameMap;
            if (!coachIds.isEmpty()) {
                List<Member> coaches = memberService.listByIds(coachIds);
                coachNameMap = coaches.stream()
                        .collect(Collectors.toMap(Member::getId, Member::getName));
            } else {
                coachNameMap = new HashMap<>();
            }
            
            // Build team information Map, including coach name
            teams.stream()
                    .filter(Objects::nonNull)
                    .forEach(team -> {
                        if (team.getCoachId() != null && coachNameMap.containsKey(team.getCoachId())) {
                            team.setCoachName(coachNameMap.get(team.getCoachId()));
                        }
                        teamMap.put(team.getId(), team);
                    });
        }
        
        // Build mapping from member ID to team ID
        teamMembers.forEach(tm -> memberTeamMap.put(tm.getMemberId(), tm.getTeamId()));
        
        // Get all related skill profiles
        List<String> playerIds = players.stream()
                .map(Player::getId)
                .collect(Collectors.toList());
                
        final Map<String, PlayerSkillProfile> skillProfileMap;
        if (!playerIds.isEmpty()) {
            List<PlayerSkillProfile> skillProfiles = playerSkillProfileService.listByPlayerIds(playerIds);
            skillProfileMap = skillProfiles.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(
                            PlayerSkillProfile::getPlayerId,
                            profile -> profile,
                            (existing, replacement) -> existing
                    ));
        } else {
            skillProfileMap = new HashMap<>();
        }
        
        // Assemble and return results
        return players.stream()
                .map(player -> {
                    Member member = memberMap.get(player.getMemberId());
                    if (member == null) {
                        return null;  // Skip this player if member information not found
                    }
                    
                    Team team = null;
                    String teamId = memberTeamMap.get(member.getId());  // Get team_id using member.id
                    if (teamId != null) {
                        team = teamMap.get(teamId);  // Get team information using team_id
                    }
                    
                    Member coach = null;
                    if (team != null && team.getCoachId() != null) {
                        coach = memberService.getById(team.getCoachId());
                    }
                    
                    PlayerSkillProfile skillProfile = skillProfileMap.get(player.getId());
                    return PlayerDetailVO.fromEntities(member, player, team, coach, skillProfile);
                })
                .filter(Objects::nonNull)  // Filter out null results
                .collect(Collectors.toList());
    }

    @Override
    public PlayerDetailVO getPlayerDetail(String memberId) {
        // 1. Get member basic information
        Member member = memberService.getById(memberId);
        if (member == null) {
            throw new ApiException("Member does not exist");
        }
        
        // 2. Get player information
        Player player = this.lambdaQuery()
            .eq(Player::getMemberId, memberId)
            .one();
        if (player == null) {
            throw new ApiException("Player information does not exist");
        }
        
        // 3. Get team information
        Team team = null;
        Member coach = null;
        
        // Get team_id from team_member table
        TeamMember teamMember = teamMemberService.getOne(
            new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getMemberId, memberId)
        );
        
        if (teamMember != null) {
            team = teamService.getById(teamMember.getTeamId());
            if (team != null && team.getCoachId() != null) {
                coach = memberService.getById(team.getCoachId());
            }
        }
        
        // 4. Get skill information
        PlayerSkillProfile skillProfile = skillProfileMapper.selectOne(
            new LambdaQueryWrapper<PlayerSkillProfile>()
                .eq(PlayerSkillProfile::getPlayerId, player.getId())
        );
        
        // 5. Assemble and return results
        return PlayerDetailVO.fromEntities(member, player, team, coach, skillProfile);
    }
} 