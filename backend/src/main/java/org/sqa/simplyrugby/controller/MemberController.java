package org.sqa.simplyrugby.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.sqa.simplyrugby.common.Result;
import org.sqa.simplyrugby.dto.MemberRegisterDTO;
import org.sqa.simplyrugby.entity.Member;
import org.sqa.simplyrugby.service.MemberService;
import org.sqa.simplyrugby.vo.MemberVO;
import org.sqa.simplyrugby.util.JwtUtil;
import org.sqa.simplyrugby.vo.LoginVO;
import org.sqa.simplyrugby.vo.UserInfoVO;
import org.sqa.simplyrugby.util.UserContext;
import org.sqa.simplyrugby.vo.CoachVO;
import org.sqa.simplyrugby.vo.FunctionVO;
import org.sqa.simplyrugby.vo.MemberDetailVO;
import org.sqa.simplyrugby.dto.MemberUpdateDTO;

import java.util.List;

/**
 * Member Management Interface
 */
@RestController
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final JwtUtil jwtUtil;

    /**
     * Register member
     *
     * @param registerDTO Registration information
     * @return Registration result
     */
    @PostMapping("/register")
    public Result register(@RequestBody MemberRegisterDTO registerDTO) {
        Member member = memberService.register(registerDTO);
        if (member != null) {
            return Result.success();
        }
        return Result.failed("Registration failed");
    }

    /**
     * Login
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestParam String userName, @RequestParam String password) {
        MemberVO memberVO = memberService.login(userName, password);
        if (memberVO != null) {
            // Generate JWT token containing user information
            String token = jwtUtil.generateToken(
                memberVO.getId(),
                memberVO.getAvatar(),
                memberVO.getName(),
                memberVO.getRoleName(),
                memberVO.getRoleId()
            );
            // Return token only
            return Result.success(LoginVO.of(token));
        }
        return Result.failed("Invalid username or password");
    }

    /**
     * Change password
     */
    @PutMapping("/password")
    public Result<Void> changePassword(
            @RequestParam String id,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        if (memberService.changePassword(id, oldPassword, newPassword)) {
            return Result.success();
        }
        return Result.failed("Failed to change password");
    }

    /**
     * Get member information
     */
    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable String id) {
        return Result.success(memberService.getById(id));
    }

    /**
     * Update member information
     * @param updateDTO Update information
     * @return Update result
     */
    @PutMapping("/update")
    public Result<Void> updateMember(@RequestBody MemberUpdateDTO updateDTO) {
        if (updateDTO.getId() == null) {
            return Result.failed("Member ID cannot be empty");
        }
        boolean success = memberService.updateMember(updateDTO);
        return success ? Result.success() : Result.failed("Update failed");
    }

    /**
     * Get random member list
     */
    @GetMapping("/random")
    public Result<List<MemberVO>> getRandomMembers(@RequestParam(defaultValue = "4") int count) {
        return Result.success(memberService.getRandomMembers(count));
    }

    /**
     * Get current logged-in user information
     */
    @GetMapping("/info")
    public Result<UserInfoVO> getCurrentUserInfo() {
        // Get current user ID from ThreadLocal
        UserContext userContext = UserContext.getUser();
        if (userContext == null) {
            return Result.failed("User not logged in");
        }
        
        // Get user detailed information
        UserInfoVO userInfo = memberService.getUserInfo(userContext.getMemberId());
        return Result.success(userInfo);
    }

    /**
     * Get specified user information
     */
    @GetMapping("/{id}/info")
    public Result<UserInfoVO> getUserInfo(@PathVariable String id) {
        UserInfoVO userInfo = memberService.getUserInfo(id);
        return Result.success(userInfo);
    }

    /**
     * Get coach list
     * @return Coach list, including basic information and avatar
     */
    @GetMapping("/coaches")
    public Result<List<CoachVO>> listCoaches() {
        List<CoachVO> coaches = memberService.listCoaches(null);
        return Result.success(coaches);
    }

    /**
     * Get current user's function list
     */
    @GetMapping("/functions")
    public Result<List<FunctionVO>> getCurrentUserFunctions() {
        return Result.success(memberService.getCurrentUserFunctions());
    }

    /**
     * Get paginated member list
     * @param page Page number
     * @param pageSize Items per page
     * @param name Member name (optional, fuzzy search)
     * @return Paginated result
     */
    @GetMapping("/page")
    public Result<Page<MemberVO>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        
        Page<MemberVO> pageResult = memberService.page(page, pageSize, name);
        return Result.success(pageResult);
    }

    /**
     * Get member detailed information (including Player information)
     * @param id Member ID
     * @return Member detailed information
     */
    @GetMapping("/detail/{id}")
    public Result<MemberDetailVO> getMemberDetail(@PathVariable String id) {
        MemberDetailVO detail = memberService.getMemberDetail(id);
        if (detail == null) {
            return Result.failed("Member does not exist");
        }
        return Result.success(detail);
    }

    /**
     * Get current logged-in user's detailed information (including password and Player information)
     * @return Current user's detailed information
     */
    @GetMapping("/current/detail")
    public Result<MemberDetailVO> getCurrentMemberDetail() {
        // Get current user ID from ThreadLocal
        UserContext userContext = UserContext.getUser();
        if (userContext == null) {
            return Result.failed("User not logged in");
        }
        
        MemberDetailVO detail = memberService.getMemberDetailWithPassword(userContext.getMemberId());
        if (detail == null) {
            return Result.failed("Member does not exist");
        }
        return Result.success(detail);
    }
} 