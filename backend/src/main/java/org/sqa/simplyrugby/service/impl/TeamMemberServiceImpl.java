package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.sqa.simplyrugby.entity.TeamMember;
import org.sqa.simplyrugby.mapper.TeamMemberMapper;
import org.sqa.simplyrugby.service.TeamMemberService;

@Service
public class TeamMemberServiceImpl extends ServiceImpl<TeamMemberMapper, TeamMember> implements TeamMemberService {
} 