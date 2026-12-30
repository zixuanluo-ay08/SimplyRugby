package org.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.sqa.simplyrugby.dto.MemberRegisterDTO;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.vo.MemberVO;
import org.sqa.simplyrugby.vo.UserInfoVO;
import org.sqa.simplyrugby.vo.CoachVO;
import org.sqa.simplyrugby.vo.FunctionVO;
import org.sqa.simplyrugby.vo.MemberDetailVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.sqa.simplyrugby.dto.MemberUpdateDTO;

import java.util.List;

/**
 * Member Service Interface
 */
public interface MemberService extends IService<Member> {

    /**
     * Register member
     * @param registerDTO Register information
     * @return Member information if registration is successful, otherwise null
     */
    Member register(MemberRegisterDTO registerDTO);

    /**
     * Login
     */
    MemberVO login(String userName, String password);

    /**
     * Change password
     */
    boolean changePassword(String id, String oldPassword, String newPassword);

    /**
     * Get random member list
     */
    List<MemberVO> getRandomMembers(int count);

    /**
     * Get member role name
     *
     * @param roleId Role ID
     * @return Role name, return null if member does not exist or has no role
     */
    String getRoleName(String roleId);

    /**
     * Get user detailed information
     *
     * @param memberId Member ID
     * @return User detailed information
     */
    UserInfoVO getUserInfo(String memberId);

    /**
     * Get all coach information
     * @param condition Search condition (can be fuzzy searched by coach name and team name)
     * @return Coach information list
     */
    List<CoachVO> listCoaches(String condition);

    /**
     * Get coach information of a team
     * @param coachId Coach ID
     * @return Coach information, return null if not a coach role
     */
    Member getCoachById(String coachId);

    /**
     * Get all players of a team
     * @param teamId Team ID
     * @return Player list
     */
    List<Member> getTeamPlayers(String teamId);

    /**
     * Get current user's function list
     * @return Function list
     */
    List<FunctionVO> getCurrentUserFunctions();

    /**
     * Page query member list
     * @param page Page number
     * @param pageSize Page size
     * @param name Member name (optional, fuzzy query)
     * @return Page results
     */
    Page<MemberVO> page(Integer page, Integer pageSize, String name);

    /**
     * Get member detailed information (includes Player related information)
     * @param id Member ID
     * @return Member detailed information
     */
    MemberDetailVO getMemberDetail(String id);

    /**
     * Get member detailed information (includes password)
     * @param memberId Member ID
     * @return Member detailed information
     */
    MemberDetailVO getMemberDetailWithPassword(String memberId);

    List<MemberVO> getRandomMemberList(int size);

    /**
     * Update member information
     * @param updateDTO Update information
     * @return Whether update is successful
     */
    boolean updateMember(MemberUpdateDTO updateDTO);
} 