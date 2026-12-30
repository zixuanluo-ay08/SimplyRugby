package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.sqa.simplyrugby.entity.RoleFunction;
import org.sqa.simplyrugby.mapper.RoleFunctionMapper;
import org.sqa.simplyrugby.service.RoleFunctionService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Role Function Association Service Implementation Class
 */
@Service
public class RoleFunctionServiceImpl extends ServiceImpl<RoleFunctionMapper, RoleFunction> implements RoleFunctionService {
    
    @Override
    public List<String> getFunctionIdsByRoleId(String roleId) {
        LambdaQueryWrapper<RoleFunction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleFunction::getRoleId, roleId);
        return list(wrapper).stream()
                .map(RoleFunction::getFunctionId)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<String> getRoleIdsByFunctionId(String functionId) {
        LambdaQueryWrapper<RoleFunction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleFunction::getFunctionId, functionId);
        return list(wrapper).stream()
                .map(RoleFunction::getRoleId)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatch(String roleId, List<String> functionIds) {
        // Delete original associations first
        deleteByRoleId(roleId);
        
        // Save new associations
        List<RoleFunction> roleFunctions = functionIds.stream()
                .map(functionId -> {
                    RoleFunction roleFunction = new RoleFunction();
                    roleFunction.setId(UUID.randomUUID().toString());
                    roleFunction.setRoleId(roleId);
                    roleFunction.setFunctionId(functionId);
                    return roleFunction;
                })
                .collect(Collectors.toList());
        
        return saveBatch(roleFunctions);
    }
    
    @Override
    public boolean deleteByRoleId(String roleId) {
        LambdaQueryWrapper<RoleFunction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleFunction::getRoleId, roleId);
        return remove(wrapper);
    }
} 