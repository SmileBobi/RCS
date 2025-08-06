package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.RolePermission;
import com.pinai.rcs.entity.db.UserRole;

/**
 * 用户角色库
 *
 * @author pinai
 * @date 2021/11/30
 */
public interface RolePermissionRepository {


    /**
     * 德尔关系
     *
     * @param roleId 角色id
     * @return boolean
     */
    boolean delRelation(String roleId);

    /**
     * 删除权限绑定角色
     *
     * @param permissionId 权限id
     */
    boolean delPermissionBindRole(String permissionId);

    /**
     * 添加关系
     *
     * @param rolePermission 角色权限
     * @return boolean
     */
    boolean addRelation(RolePermission rolePermission);
}
