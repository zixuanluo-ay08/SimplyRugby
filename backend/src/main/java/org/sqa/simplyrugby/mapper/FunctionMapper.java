package org.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.sqa.simplyrugby.entity.Function;
import org.sqa.simplyrugby.vo.FunctionVO;

import java.util.List;

@Mapper
public interface FunctionMapper extends BaseMapper<Function> {
    
    @Select("SELECT " +
            "f.id AS function_id, " +
            "f.name AS function_name, " +
            "f.url, " +
            "f.is_menu, " +
            "f.parent_id " +
            "FROM `role` r " +
            "JOIN `role_function` rf ON r.id = rf.role_id " +
            "JOIN `function` f ON rf.function_id = f.id " +
            "WHERE r.id = #{roleId}")
    List<FunctionVO> getFunctionsByRoleId(String roleId);
} 