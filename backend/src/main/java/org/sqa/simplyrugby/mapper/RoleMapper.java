package org.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.sqa.simplyrugby.entity.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * Role Mapper Interface
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
    
    @Select("SELECT r.role_name FROM role r " +
            "INNER JOIN member_role mr ON r.id = mr.role_id " +
            "WHERE mr.member_id = #{memberId}")
    String selectRoleNameByMemberId(String memberId);
} 