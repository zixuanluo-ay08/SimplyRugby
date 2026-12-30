package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.sqa.simplyrugby.dto.MemberRegisterDTO;
import org.sqa.simplyrugby.dto.MemberUpdateDTO;
import org.sqa.simplyrugby.entity.*;
import org.sqa.simplyrugby.mapper.MemberMapper;
import org.sqa.simplyrugby.mapper.PlayerMapper;
import org.sqa.simplyrugby.mapper.RoleMapper;
import org.sqa.simplyrugby.mapper.TeamMapper;
import org.sqa.simplyrugby.mapper.TeamMemberMapper;
import org.sqa.simplyrugby.service.MemberRoleService;
import org.sqa.simplyrugby.service.MemberService;
import org.sqa.simplyrugby.util.SecurityUtil;
import org.sqa.simplyrugby.util.SnowflakeIdGenerator;
import org.sqa.simplyrugby.vo.MemberVO;
import org.sqa.simplyrugby.constant.RoleConstant;
import org.sqa.simplyrugby.exception.ApiException;
import org.sqa.simplyrugby.vo.UserInfoVO;
import org.sqa.simplyrugby.service.TeamService;
import org.sqa.simplyrugby.vo.CoachVO;
import org.sqa.simplyrugby.mapper.FunctionMapper;
import org.sqa.simplyrugby.vo.FunctionVO;
import org.sqa.simplyrugby.util.UserContext;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.sqa.simplyrugby.vo.MemberDetailVO;
import org.sqa.simplyrugby.mapper.PlayerSkillProfileMapper;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Arrays;

/**
 * Member Service Implementation Class
 */
@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    private final MemberRoleService memberRoleService;
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private PlayerMapper playerMapper;
    @Autowired
    private TeamMapper teamMapper;
    @Autowired
    private TeamMemberMapper teamMemberMapper;
    @Autowired
    private FunctionMapper functionMapper;
    private final SnowflakeIdGenerator snowflakeIdGenerator;
    @Autowired
    private PlayerSkillProfileMapper playerSkillProfileMapper;
    
    // Default avatar
    private static final String DEFAULT_AVATAR = "https://ai-public.mastergo.com/ai/img_res/5dfa03ff29df7e81329eae20a12b0ceb.jpg";

    public MemberServiceImpl(MemberRoleService memberRoleService,
                           RoleMapper roleMapper,
                           PlayerMapper playerMapper,
                           TeamMapper teamMapper,
                           TeamMemberMapper teamMemberMapper,
                           FunctionMapper functionMapper,
                           SnowflakeIdGenerator snowflakeIdGenerator) {
        this.memberRoleService = memberRoleService;
        this.roleMapper = roleMapper;
        this.playerMapper = playerMapper;
        this.teamMapper = teamMapper;
        this.teamMemberMapper = teamMemberMapper;
        this.functionMapper = functionMapper;
        this.snowflakeIdGenerator = snowflakeIdGenerator;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Member register(MemberRegisterDTO registerDTO) {
        // Validate role name
        String memberType = registerDTO.getMemberType();
        
        // Query role from database
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(Role::getRoleName, memberType);
        Role role = roleMapper.selectOne(roleWrapper);
        if (role == null) {
            throw new ApiException("Invalid member type");
        }

        // 1. Generate member ID (20-digit snowflake algorithm)
        String memberId = snowflakeIdGenerator.nextId();
        
        // 2. Generate random salt
        String salt = SecurityUtil.generateSalt();
        
        // 3. Create and save Member
        Member member = new Member();
        member.setId(memberId);
        member.setUserName(registerDTO.getUserName());
        member.setSalt(salt);
        member.setPassword(SecurityUtil.encryptPassword(registerDTO.getPassword(), salt));
        member.setName(registerDTO.getName());
        member.setAddress(registerDTO.getAddress());
        member.setPostcode(registerDTO.getPostcode());
        member.setSruNumber(registerDTO.getSruNumber());
        member.setDateOfBirth(registerDTO.getDateOfBirth());
        member.setTelNumber(registerDTO.getTelNumber());
        member.setMobileNumber(registerDTO.getMobileNumber());
        member.setEmail(registerDTO.getEmail());
        // Set avatar, use default if not provided
        member.setAvatar(StringUtils.hasText(registerDTO.getAvatar()) ? 
                registerDTO.getAvatar() : DEFAULT_AVATAR);
        
        if (!save(member)) {
            throw new RuntimeException("Failed to save member information");
        }
        
        // 4. Create member role association
        MemberRole memberRole = new MemberRole();
        memberRole.setId(snowflakeIdGenerator.nextId());
        memberRole.setMemberId(memberId);
        memberRole.setRoleId(role.getId());
        if (!memberRoleService.save(memberRole)) {
            throw new RuntimeException("Failed to save member role association");
        }
        
        // 5. If Player Member type, save Player information
        if (RoleConstant.PLAYER_MEMBER.equals(memberType)) {
            Player player = new Player();
            player.setId(snowflakeIdGenerator.nextId());
            player.setMemberId(memberId);
            player.setTeamId(registerDTO.getTeamId());
            player.setPosition(registerDTO.getPosition());
            player.setGuardian1Name(registerDTO.getGuardian1Name());
            player.setGuardian1Relationship(registerDTO.getGuardian1Relationship());
            player.setGuardian1Address(registerDTO.getGuardian1Address());
            player.setGuardian1Tel(registerDTO.getGuardian1Tel());
            player.setGuardian2Name(registerDTO.getGuardian2Name());
            player.setGuardian2Relationship(registerDTO.getGuardian2Relationship());
            player.setGuardian2Address(registerDTO.getGuardian2Address());
            player.setGuardian2Tel(registerDTO.getGuardian2Tel());
            player.setDoctorName(registerDTO.getDoctorName());
            player.setDoctorTel(registerDTO.getDoctorTel());
            player.setDoctorAddress(registerDTO.getDoctorAddress());
            player.setKnownHealthIssues(registerDTO.getKnownHealthIssues());
            
            if (playerMapper.insert(player) != 1) {
                throw new RuntimeException("Failed to save player information");
            }
        }
        
        return member;
    }

    @Override
    public MemberVO login(String userName, String password) {
        // Query member by username
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getUserName, userName);
        Member member = getOne(wrapper);

        if (member == null) {
            return null;
        }

        // Verify password
        if (!SecurityUtil.verifyPassword(password, member.getSalt(), member.getPassword())) {
            return null;
        }

        // Get member role information
        LambdaQueryWrapper<MemberRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(MemberRole::getMemberId, member.getId());
        MemberRole memberRole = memberRoleService.getOne(roleWrapper);
        
        if (memberRole == null) {
            return null;
        }
        
        // Get role name
        Role role = roleMapper.selectById(memberRole.getRoleId());
        if (role == null) {
            return null;
        }
        
        // Return MemberVO
        return MemberVO.fromMember(member, role.getRoleName(), role.getId());
    }

    @Override
    public boolean changePassword(String id, String oldPassword, String newPassword) {
        // Get member information
        Member member = getById(id);
        if (member == null) {
            return false;
        }

        // Verify old password
        if (!SecurityUtil.verifyPassword(oldPassword, member.getSalt(), member.getPassword())) {
            return false;
        }

        // Generate new salt
        String newSalt = SecurityUtil.generateSalt();
        member.setSalt(newSalt);

        // Encrypt new password
        String encryptedPassword = SecurityUtil.encryptPassword(newPassword, newSalt);
        member.setPassword(encryptedPassword);

        return updateById(member);
    }

    @Override
    public List<MemberVO> getRandomMembers(int count) {
        // Get all members
        List<Member> members = list();

        // Shuffle randomly
        Collections.shuffle(members);

        // Get member role information
        List<String> memberIds = members.stream()
                .map(Member::getId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<MemberRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(MemberRole::getMemberId, memberIds);
        List<MemberRole> memberRoles = memberRoleService.list(wrapper);

        // Build mapping from member ID to role ID
        Map<String, String> memberRoleMap = memberRoles.stream()
                .collect(Collectors.toMap(
                        MemberRole::getMemberId,
                        MemberRole::getRoleId
                ));

        // Take first count items and convert to VO
        return members.stream()
                .limit(count)
                .map(member -> {
                    String roleId = memberRoleMap.get(member.getId());
                    Role role = roleMapper.selectById(roleId);
                    return MemberVO.fromMember(member, role.getRoleName(), roleId);
                })
                .collect(Collectors.toList());
    }

    @Override
    public String getRoleName(String id) {
        // First try to get role by roleId
        Role role = roleMapper.selectById(id);
        if (role != null) {
            return role.getRoleName();
        }
        
        // If not found, try to get role by memberId
        LambdaQueryWrapper<MemberRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberRole::getMemberId, id);
        MemberRole memberRole = memberRoleService.getOne(wrapper);
        if (memberRole != null) {
            role = roleMapper.selectById(memberRole.getRoleId());
            if (role != null) {
                return role.getRoleName();
            }
        }
        
        return null;
    }

    @Override
    public UserInfoVO getUserInfo(String memberId) {
        // 1. Get member basic information
        Member member = getById(memberId);
        if (member == null) {
            throw new ApiException("User does not exist");
        }
        
        // 2. Get role information
        LambdaQueryWrapper<MemberRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(MemberRole::getMemberId, memberId);
        MemberRole memberRole = memberRoleService.getOne(roleWrapper);
        if (memberRole == null) {
            throw new ApiException("User role does not exist");
        }

        Role role = roleMapper.selectById(memberRole.getRoleId());
        if (role == null) {
            throw new ApiException("Role does not exist");
        }

        // 3. If Player Member, get player information
        Player player = null;
        String teamName = null;
        if (RoleConstant.PLAYER_MEMBER.equals(role.getRoleName())) {
            LambdaQueryWrapper<Player> playerWrapper = new LambdaQueryWrapper<>();
            playerWrapper.eq(Player::getMemberId, memberId);
            player = playerMapper.selectOne(playerWrapper);
            
            if (player != null && player.getTeamId() != null) {
                Team team = teamMapper.selectById(player.getTeamId());
                if (team != null) {
                    teamName = team.getTeamName();
                }
            }
        }

        // 4. Assemble and return result
        return UserInfoVO.fromEntities(member, role, player, teamName);
    }

    @Override
    public List<CoachVO> listCoaches(String condition) {
        // 1. Get coach role ID
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(Role::getRoleName, RoleConstant.COACH);
        Role coachRole = roleMapper.selectOne(roleWrapper);
        if (coachRole == null) {
            return Collections.emptyList();
        }

        // 2. Get all coach member IDs
        LambdaQueryWrapper<MemberRole> memberRoleWrapper = new LambdaQueryWrapper<>();
        memberRoleWrapper.eq(MemberRole::getRoleId, coachRole.getId());
        List<MemberRole> memberRoles = memberRoleService.list(memberRoleWrapper);
        if (memberRoles.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> coachMemberIds = memberRoles.stream()
                .map(MemberRole::getMemberId)
                .collect(Collectors.toList());

        // 3. Get all coach member information (add name search condition)
        LambdaQueryWrapper<Member> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.in(Member::getId, coachMemberIds);
        if (StringUtils.hasText(condition)) {
            memberWrapper.like(Member::getName, condition);
        }
        List<Member> coaches = list(memberWrapper);
        
        if (coaches.isEmpty()) {
            return Collections.emptyList();
        }

        // 4. Get all team information (add team name search condition)
        LambdaQueryWrapper<Team> teamWrapper = new LambdaQueryWrapper<>();
        teamWrapper.in(Team::getCoachId, coaches.stream().map(Member::getId).collect(Collectors.toList()));
        if (StringUtils.hasText(condition)) {
            teamWrapper.like(Team::getTeamName, condition);
        }
        List<Team> allTeams = teamMapper.selectList(teamWrapper);

        // If there is a search condition and only matches the team, need to re-get the corresponding coach information
        if (StringUtils.hasText(condition) && !allTeams.isEmpty()) {
            List<String> matchedCoachIds = allTeams.stream()
                    .map(Team::getCoachId)
                    .distinct()
                    .collect(Collectors.toList());
            
            // Re-get matched coach information
            memberWrapper = new LambdaQueryWrapper<>();
            memberWrapper.in(Member::getId, matchedCoachIds);
            coaches = list(memberWrapper);
        }

        // 5. Group team information by coach ID
        Map<String, List<Team>> coachTeamsMap = allTeams.stream()
                .collect(Collectors.groupingBy(Team::getCoachId));

        // 6. Assemble and return result
        return coaches.stream().map(coach -> {
            CoachVO coachVO = CoachVO.fromMember(coach);
            List<Team> coachTeams = coachTeamsMap.getOrDefault(coach.getId(), Collections.emptyList());
            List<CoachVO.TeamInfo> teamInfos = coachTeams.stream()
                    .map(CoachVO.TeamInfo::fromTeam)
                    .collect(Collectors.toList());
            coachVO.setTeams(teamInfos);
            return coachVO;
        }).collect(Collectors.toList());
    }

    @Override
    public Member getCoachById(String coachId) {
        Member coach = this.getById(coachId);
        if (coach != null) {
            // Verify whether it is a coach role
            MemberRole coachRole = memberRoleService.lambdaQuery()
                .eq(MemberRole::getMemberId, coach.getId())
                .one();
            if (coachRole != null) {
                Role role = roleMapper.selectById(coachRole.getRoleId());
                if (role != null && "Coach".equals(role.getRoleName())) {
                    return coach;
                }
            }
        }
        return null;
    }

    @Override
    public List<Member> getTeamPlayers(String teamId) {
        // 1. Get all team member IDs
        List<String> memberIds = teamMemberMapper.selectList(
            new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getTeamId, teamId)
        ).stream().map(TeamMember::getMemberId).collect(Collectors.toList());

        if (memberIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. Get all member information
        List<Member> members = this.listByIds(memberIds);

        // 3. Filter out members with player role
        return members.stream()
            .filter(member -> {
                MemberRole memberRole = memberRoleService.lambdaQuery()
                    .eq(MemberRole::getMemberId, member.getId())
                    .one();
                if (memberRole != null) {
                    Role role = roleMapper.selectById(memberRole.getRoleId());
                    return role != null && "Player Member".equals(role.getRoleName());
                }
                return false;
            })
            .collect(Collectors.toList());
    }

    @Override
    public List<FunctionVO> getCurrentUserFunctions() {
        // Get roleId of current user from UserContext
        String roleId = UserContext.getUser().getRoleId();
        if (!StringUtils.hasText(roleId)) {
            throw new ApiException("User not logged in or role information missing");
        }
        
        // Query all functions of this role
        return functionMapper.getFunctionsByRoleId(roleId);
    }

    @Override
    public Page<MemberVO> page(Integer page, Integer pageSize, String name) {
        // Create paging object
        Page<Member> memberPage = new Page<>(page, pageSize);
        
        // Build query conditions
        LambdaQueryWrapper<Member> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            queryWrapper.like(Member::getName, name);
        }
        
        // Execute paging query
        page(memberPage, queryWrapper);
        
        // Convert to MemberVO
        Page<MemberVO> voPage = new Page<>(memberPage.getCurrent(), memberPage.getSize(), memberPage.getTotal());
        List<MemberVO> voList = memberPage.getRecords().stream()
                .map(member -> {
                    // Get role information
                    MemberRole memberRole = memberRoleService.getOne(
                            new LambdaQueryWrapper<MemberRole>()
                                    .eq(MemberRole::getMemberId, member.getId())
                    );
                    Role role = roleMapper.selectById(memberRole.getRoleId());
                    
                    return MemberVO.fromMember(member, role.getRoleName(), role.getId());
                })
                .collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public MemberDetailVO getMemberDetail(String memberId) {
        // 1. Get member basic information
        Member member = getById(memberId);
        if (member == null) {
            System.out.println("Member not found for id: " + memberId);
            return null;
        }
        System.out.println("Found member: " + member.getName() + ", ID: " + member.getId());
        
        // 2. Get role information
        LambdaQueryWrapper<MemberRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(MemberRole::getMemberId, memberId);
        MemberRole memberRole = memberRoleService.getOne(roleWrapper);
        if (memberRole == null) {
            System.out.println("MemberRole not found for memberId: " + memberId);
            return null;
        }
        System.out.println("Found memberRole, roleId: " + memberRole.getRoleId());
        
        Role role = roleMapper.selectById(memberRole.getRoleId());
        if (role == null) {
            System.out.println("Role not found for roleId: " + memberRole.getRoleId());
            return null;
        }
        System.out.println("Found role: " + role.getRoleName());
        
        // 3. If Player Member, get player information
        Player player = null;
        Team team = null;
        Member coach = null;
        PlayerSkillProfile skillProfile = null;
        
        if (RoleConstant.PLAYER_MEMBER.equals(role.getRoleName())) {
            // Get Player information
            LambdaQueryWrapper<Player> playerWrapper = new LambdaQueryWrapper<>();
            playerWrapper.eq(Player::getMemberId, memberId);
            player = playerMapper.selectOne(playerWrapper);
            
            if (player != null) {
                System.out.println("Found player info, playerId: " + player.getId());
                
                // Get team information from team_member table
                TeamMember teamMember = teamMemberMapper.selectOne(
                    new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getMemberId, memberId)
                );
                
                if (teamMember != null) {
                    // Get team information
                    team = teamMapper.selectById(teamMember.getTeamId());
                    if (team != null) {
                        System.out.println("Found team: " + team.getTeamName());
                        if (team.getCoachId() != null) {
                            // Get coach information
                            coach = getById(team.getCoachId());
                            if (coach != null) {
                                System.out.println("Found coach: " + coach.getName());
                            }
                        }
                    }
                }
                
                // Get skill assessment information
                LambdaQueryWrapper<PlayerSkillProfile> skillWrapper = new LambdaQueryWrapper<>();
                skillWrapper.eq(PlayerSkillProfile::getPlayerId, player.getId());
                skillProfile = playerSkillProfileMapper.selectOne(skillWrapper);
                if (skillProfile != null) {
                    System.out.println("Found skill profile for player");
                }
            }
        } else {
            System.out.println("Member is not a Player Member, skipping player info retrieval");
        }
        
        // 4. Assemble and return result
        return MemberDetailVO.fromEntities(member, role.getRoleName(), player, team, coach, skillProfile);
    }

    @Override
    public MemberDetailVO getMemberDetailWithPassword(String memberId) {
        // 1. Get member basic information
        Member member = getById(memberId);
        if (member == null) {
            return null;
        }
        
        // 2. Get role information
        LambdaQueryWrapper<MemberRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(MemberRole::getMemberId, memberId);
        MemberRole memberRole = memberRoleService.getOne(roleWrapper);
        if (memberRole == null) {
            return null;
        }
        
        Role role = roleMapper.selectById(memberRole.getRoleId());
        if (role == null) {
            return null;
        }
        
        // 3. If Player Member, get player information
        Player player = null;
        Team team = null;
        Member coach = null;
        PlayerSkillProfile skillProfile = null;
        
        if (RoleConstant.PLAYER_MEMBER.equals(role.getRoleName())) {
            // Get Player information
            LambdaQueryWrapper<Player> playerWrapper = new LambdaQueryWrapper<>();
            playerWrapper.eq(Player::getMemberId, memberId);
            player = playerMapper.selectOne(playerWrapper);
            
            if (player != null) {
                // Get team information from team_member table
                TeamMember teamMember = teamMemberMapper.selectOne(
                    new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getMemberId, memberId)
                );
                
                if (teamMember != null) {
                    // Get team information
                    team = teamMapper.selectById(teamMember.getTeamId());
                    if (team != null && team.getCoachId() != null) {
                        // Get coach information
                        coach = getById(team.getCoachId());
                    }
                }
                
                // Get skill assessment information
                LambdaQueryWrapper<PlayerSkillProfile> skillWrapper = new LambdaQueryWrapper<>();
                skillWrapper.eq(PlayerSkillProfile::getPlayerId, player.getId());
                skillProfile = playerSkillProfileMapper.selectOne(skillWrapper);
            }
        }
        
        // 4. Assemble and return result
        return MemberDetailVO.fromEntities(member, role.getRoleName(), player, team, coach, skillProfile);
    }

    @Override
    public List<MemberVO> getRandomMemberList(int size) {
        // ... existing code ...
        return null; // Placeholder return, actual implementation needed
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMember(MemberUpdateDTO updateDTO) {
        // 1. Verify member existence
        Member member = getById(updateDTO.getId());
        if (member == null) {
            throw new ApiException("Member does not exist");
        }

        // 2. Get member role
        LambdaQueryWrapper<MemberRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(MemberRole::getMemberId, updateDTO.getId());
        MemberRole memberRole = memberRoleService.getOne(roleWrapper);
        if (memberRole == null) {
            throw new ApiException("Member role does not exist");
        }

        Role role = roleMapper.selectById(memberRole.getRoleId());
        if (role == null) {
            throw new ApiException("Role does not exist");
        }

        // 3. Handle password update (only update when password is not null and not empty)
        if (updateDTO.getPassword() != null && !updateDTO.getPassword().trim().isEmpty()) {
            // Generate new salt and encrypt password
            String newSalt = SecurityUtil.generateSalt();
            member.setSalt(newSalt);
            member.setPassword(SecurityUtil.encryptPassword(updateDTO.getPassword(), newSalt));
        }

        // 4. Update Member basic information
        member.setName(updateDTO.getName());
        member.setAddress(updateDTO.getAddress());
        member.setPostcode(updateDTO.getPostcode());
        member.setSruNumber(updateDTO.getSruNumber());
        member.setDateOfBirth(updateDTO.getDateOfBirth());
        member.setTelNumber(updateDTO.getTelNumber());
        member.setMobileNumber(updateDTO.getMobileNumber());
        member.setEmail(updateDTO.getEmail());
        if (StringUtils.hasText(updateDTO.getAvatar())) {
            member.setAvatar(updateDTO.getAvatar());
        }

        boolean success = updateById(member);
        if (!success) {
            throw new ApiException("Failed to update member basic information");
        }

        // 5. If Player Member, update player information
        if (RoleConstant.PLAYER_MEMBER.equals(role.getRoleName())) {
            LambdaQueryWrapper<Player> playerWrapper = new LambdaQueryWrapper<>();
            playerWrapper.eq(Player::getMemberId, updateDTO.getId());
            Player player = playerMapper.selectOne(playerWrapper);
            
            if (player == null) {
                throw new ApiException("Player information does not exist");
            }

            // Update Player information
            player.setPosition(updateDTO.getPosition());
            player.setTeamId(updateDTO.getTeamId());
            player.setGuardian1Name(updateDTO.getGuardian1Name());
            player.setGuardian1Relationship(updateDTO.getGuardian1Relationship());
            player.setGuardian1Address(updateDTO.getGuardian1Address());
            player.setGuardian1Tel(updateDTO.getGuardian1Tel());
            player.setGuardian2Name(updateDTO.getGuardian2Name());
            player.setGuardian2Relationship(updateDTO.getGuardian2Relationship());
            player.setGuardian2Address(updateDTO.getGuardian2Address());
            player.setGuardian2Tel(updateDTO.getGuardian2Tel());
            player.setDoctorName(updateDTO.getDoctorName());
            player.setDoctorTel(updateDTO.getDoctorTel());
            player.setDoctorAddress(updateDTO.getDoctorAddress());
            player.setKnownHealthIssues(updateDTO.getKnownHealthIssues());

            success = playerMapper.updateById(player) > 0;
            if (!success) {
                throw new ApiException("Failed to update player information");
            }
        }

        return true;
    }
} 