package com.pinai.rcs.service;

import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.dto.RolePermissionInfoDTO;
import com.pinai.rcs.entity.dto.RoleQueryDTO;

import java.util.List;

public interface RoleService {

    /**
     * 创建角色
     *
     * @param role 角色
     * @return {@link Role}
     */
    Role createRole(Role role);

    /**
     * 更新的作用
     *
     * @param role 角色
     * @return boolean
     */
    boolean updateRole(Role role);

    /**
     * 德尔的作用
     *
     * @param roleId 角色id
     * @return boolean
     */
    boolean delRole(String roleId);

    /**
     * 获取角色权限关系
     *
     * @param roleId 角色id
     * @return {@link List<PermissionDO>}
     */
    List<PermissionDO> getRolePermissionRelation(String roleId);

    /**
     * 角色列表
     *
     * @return {@link List<Role>}
     */
    List<Role> roleList();

    /**
     * 页面查询
     *
     * @param dto dto
     * @return {@link PageResult<Role>}
     */
    PageResult<Role> pageQuery(RoleQueryDTO dto);


}
