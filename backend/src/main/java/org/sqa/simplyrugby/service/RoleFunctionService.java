package org.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.sqa.simplyrugby.entity.RoleFunction;

import java.util.List;

/**
 * Role function association service interface
 */
public interface RoleFunctionService extends IService<RoleFunction> {
    
    /**
     * Get function ID list by role ID
     */
    List<String> getFunctionIdsByRoleId(String roleId);
    
    /**
     * Get role ID list by function ID
     */
    List<String> getRoleIdsByFunctionId(String functionId);
    
    /**
     * Save role function association in batch
     */
    boolean saveBatch(String roleId, List<String> functionIds);
    
    /**
     * Delete all function associations of a role
     */
    boolean deleteByRoleId(String roleId);
} 