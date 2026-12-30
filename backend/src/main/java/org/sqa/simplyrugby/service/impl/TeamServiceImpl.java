package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.sqa.simplyrugby.entity.Team;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.entity.Player;
import org.sqa.simplyrugby.mapper.TeamMapper;
import org.sqa.simplyrugby.mapper.PlayerMapper;
import org.sqa.simplyrugby.service.TeamService;
import org.sqa.simplyrugby.service.MemberService;
import org.sqa.simplyrugby.vo.TeamListVO;
import org.sqa.simplyrugby.vo.TeamSummaryVO;
import org.sqa.simplyrugby.mapper.MemberMapper;
import org.sqa.simplyrugby.util.UserContext;
import org.sqa.simplyrugby.exception.ApiException;
import org.sqa.simplyrugby.entity.TeamMember;
import org.sqa.simplyrugby.entity.MemberRole;
import org.sqa.simplyrugby.entity.Role;
import org.sqa.simplyrugby.mapper.TeamMemberMapper;
import org.sqa.simplyrugby.service.MemberRoleService;
import org.sqa.simplyrugby.vo.MemberVO;
import org.sqa.simplyrugby.mapper.RoleMapper;
import org.springframework.transaction.annotation.Transactional;
import org.sqa.simplyrugby.dto.TeamMemberAddDTO;
import org.sqa.simplyrugby.service.TeamMemberService;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Collections;
import java.util.Map;

@Service
public class TeamServiceImpl extends ServiceImpl<TeamMapper, Team> implements TeamService {
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private MemberService memberService;
    
    @Autowired
    private PlayerMapper playerMapper;
    
    @Autowired
    private TeamMemberMapper teamMemberMapper;
    
    @Autowired
    private TeamMemberService teamMemberService;
    
    @Autowired
    private MemberRoleService memberRoleService;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Override
    public List<TeamListVO> getTeamList(String condition) {
        // Get all teams, filter by condition if provided
        List<Team> teams;
        if (StringUtils.hasText(condition)) {
            teams = this.lambdaQuery()
                .like(Team::getTeamName, condition)
                .list();
        } else {
            teams = this.list();
        }
        
        // Convert to VO
        return teams.stream().map(team -> {
            TeamListVO vo = TeamListVO.fromTeam(team);
            
            // Get and set coach information
            Member coach = memberService.getCoachById(team.getCoachId());
            if (coach != null) {
                vo.setCoach(TeamListVO.fromCoach(coach));
            }
            
            // Get and set player list
            List<Player> players = playerMapper.selectList(
                new LambdaQueryWrapper<Player>()
                    .eq(Player::getTeamId, team.getId())
            );
            
            if (!players.isEmpty()) {
                // Get player basic information
                List<String> memberIds = players.stream()
                    .map(Player::getMemberId)
                    .collect(Collectors.toList());
                
                List<Member> members = memberMapper.selectBatchIds(memberIds);
                
                // Create mapping from memberId to Player
                Map<String, Player> playerMap = players.stream()
                    .collect(Collectors.toMap(
                        Player::getMemberId,
                        player -> player
                    ));
                
                // Set player list with position information
                vo.setPlayers(members.stream()
                    .map(member -> {
                        TeamListVO.PlayerInfo playerInfo = TeamListVO.fromPlayer(member);
                        Player player = playerMap.get(member.getId());
                        if (player != null) {
                            playerInfo.setPosition(player.getPosition());
                        }
                        return playerInfo;
                    })
                    .collect(Collectors.toList()));
            } else {
                vo.setPlayers(Collections.emptyList());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Page<TeamSummaryVO> getTeamSummaryList(String condition, Integer pageNum, Integer pageSize) {
        // Get current user information
        UserContext userContext = UserContext.getUser();
        if (userContext == null) {
            throw new ApiException("User not logged in");
        }

        // 1. Create pagination object
        Page<Team> page = new Page<>(pageNum, pageSize);
        
        // 2. Build query conditions
        LambdaQueryWrapper<Team> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(condition)) {
            queryWrapper.like(Team::getTeamName, condition);
        }

        // If user is a coach, only show teams they are responsible for
        if ("Coach".equals(userContext.getRoleName())) {
            queryWrapper.eq(Team::getCoachId, userContext.getMemberId());
        }
        
        // 3. Execute paginated query
        Page<Team> teamPage = this.page(page, queryWrapper);
        
        // 4. Convert to VO
        List<TeamSummaryVO> records = teamPage.getRecords().stream().map(team -> {
            TeamSummaryVO vo = new TeamSummaryVO();
            vo.setId(team.getId());
            vo.setName(team.getTeamName());
            vo.setCreateDate(team.getCreateDate());
            vo.setLogo(team.getLogo());

            // Get team member count
            LambdaQueryWrapper<Player> playerQuery = new LambdaQueryWrapper<>();
            playerQuery.eq(Player::getTeamId, team.getId());
            Long count = playerMapper.selectCount(playerQuery);
            vo.setMemberCount(count.intValue());

            // Get coach information
            Member coach = memberService.getById(team.getCoachId());
            if (coach != null) {
                TeamSummaryVO.CoachInfo coachInfo = new TeamSummaryVO.CoachInfo();
                coachInfo.setId(coach.getId());
                coachInfo.setName(coach.getName());
                coachInfo.setTelNumber(coach.getTelNumber());
                coachInfo.setMobileNumber(coach.getMobileNumber());
                vo.setCoach(coachInfo);
            }

            return vo;
        }).collect(Collectors.toList());
        
        // 5. Create VO pagination object and return
        Page<TeamSummaryVO> voPage = new Page<>(pageNum, pageSize, teamPage.getTotal());
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    public boolean updateCoach(String teamId, String coachId) {
        // 1. Check if team exists
        Team team = this.getById(teamId);
        if (team == null) {
            return false;
        }

        // 2. Check if coach exists and has coach role
        Member coach = memberService.getCoachById(coachId);
        if (coach == null) {
            return false;
        }

        // 3. Update team's coach ID
        team.setCoachId(coachId);
        return this.updateById(team);
    }

    @Override
    public List<MemberVO> getPlayersWithoutTeam() {
        // 1. 获取Player Member角色ID
        Role playerRole = roleMapper.selectOne(
            new LambdaQueryWrapper<Role>()
                .eq(Role::getRoleName, "Player Member")
        );
        if (playerRole == null) {
            return Collections.emptyList();
        }

        // 2. 获取所有具有Player Member角色的用户ID
        List<String> playerMemberIds = memberRoleService.list(
            new LambdaQueryWrapper<MemberRole>()
                .eq(MemberRole::getRoleId, playerRole.getId())
        ).stream().map(MemberRole::getMemberId).collect(Collectors.toList());

        if (playerMemberIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 获取已经有球队的用户ID
        List<String> membersWithTeam = teamMemberMapper.selectList(null)
            .stream()
            .map(TeamMember::getMemberId)
            .collect(Collectors.toList());

        // 4. 过滤出没有球队的球员ID
        List<String> membersWithoutTeam = playerMemberIds.stream()
            .filter(id -> !membersWithTeam.contains(id))
            .collect(Collectors.toList());

        if (membersWithoutTeam.isEmpty()) {
            return Collections.emptyList();
        }

        // 5. 获取这些球员的详细信息
        List<Member> members = memberMapper.selectBatchIds(membersWithoutTeam);

        // 6. 转换为VO并返回
        return members.stream()
            .map(member -> MemberVO.fromMember(member, "Player Member", playerRole.getId()))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAddMembers(TeamMemberAddDTO addDTO) {
        if (addDTO.getTeamId() == null || addDTO.getMemberIds() == null || addDTO.getMemberIds().isEmpty()) {
            return false;
        }

        // 1. 验证球队是否存在
        Team team = this.getById(addDTO.getTeamId());
        if (team == null) {
            return false;
        }

        // 2. 验证所有成员都是Player Member角色
        Role playerRole = roleMapper.selectOne(
            new LambdaQueryWrapper<Role>()
                .eq(Role::getRoleName, "Player Member")
        );
        if (playerRole == null) {
            return false;
        }

        List<MemberRole> memberRoles = memberRoleService.list(
            new LambdaQueryWrapper<MemberRole>()
                .eq(MemberRole::getRoleId, playerRole.getId())
                .in(MemberRole::getMemberId, addDTO.getMemberIds())
        );

        if (memberRoles.size() != addDTO.getMemberIds().size()) {
            return false; // 有些ID不是Player Member角色
        }

        // 3. 验证这些成员当前没有球队
        List<TeamMember> existingTeamMembers = teamMemberMapper.selectList(
            new LambdaQueryWrapper<TeamMember>()
                .in(TeamMember::getMemberId, addDTO.getMemberIds())
        );

        if (!existingTeamMembers.isEmpty()) {
            return false; // 有些成员已经有球队了
        }

        // 4. 批量插入team_member记录
        List<TeamMember> teamMembers = addDTO.getMemberIds().stream()
            .map(memberId -> {
                TeamMember teamMember = new TeamMember();
                teamMember.setTeamId(addDTO.getTeamId());
                teamMember.setMemberId(memberId);
                return teamMember;
            })
            .collect(Collectors.toList());

        return teamMemberService.saveBatch(teamMembers);
    }

    @Override
    public List<MemberVO> getTeamMembers(String teamId) {
        // 1. 获取Player Member角色
        Role playerRole = roleMapper.selectOne(
            new LambdaQueryWrapper<Role>()
                .eq(Role::getRoleName, "Player Member")
        );
        
        if (playerRole == null) {
            return Collections.emptyList();
        }
        
        // 2. 从team_member表获取该球队的所有成员ID
        List<TeamMember> teamMembers = teamMemberMapper.selectList(
            new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getTeamId, teamId)
        );
        
        if (teamMembers.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 3. 获取所有成员ID
        List<String> memberIds = teamMembers.stream()
                .map(TeamMember::getMemberId)
                .collect(Collectors.toList());
        
        // 4. 获取所有Player Member角色的成员ID
        List<String> playerMemberIds = memberRoleService.list(
            new LambdaQueryWrapper<MemberRole>()
                .eq(MemberRole::getRoleId, playerRole.getId())
                .in(MemberRole::getMemberId, memberIds)
        ).stream().map(MemberRole::getMemberId).collect(Collectors.toList());
        
        if (playerMemberIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 5. 获取所有成员基本信息
        List<Member> members = memberService.listByIds(playerMemberIds);
        
        // 6. 转换为MemberVO并返回
        return members.stream()
                .map(member -> MemberVO.fromMember(member, "Player Member", playerRole.getId()))
                .collect(Collectors.toList());
    }
} 