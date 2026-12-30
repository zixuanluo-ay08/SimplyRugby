package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.sqa.simplyrugby.entity.MemberRole;
import org.sqa.simplyrugby.mapper.MemberRoleMapper;
import org.sqa.simplyrugby.service.MemberRoleService;
import org.springframework.stereotype.Service;

/**
 * Member Role Service Implementation Class
 */
@Service
public class MemberRoleServiceImpl extends ServiceImpl<MemberRoleMapper, MemberRole> implements MemberRoleService {
} 