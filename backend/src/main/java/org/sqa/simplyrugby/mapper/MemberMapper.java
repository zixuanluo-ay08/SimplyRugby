package org.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.sqa.simplyrugby.entity.Member;
import org.apache.ibatis.annotations.Mapper;

/**
 * Member Mapper Interface
 */
@Mapper
public interface MemberMapper extends BaseMapper<Member> {
} 