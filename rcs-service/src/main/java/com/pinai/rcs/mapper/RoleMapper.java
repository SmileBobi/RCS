package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.dto.RolePermissionInfoDTO;

import java.util.List;

/**
 * 角色映射器
 *
 * @author pinai
 * @date 2021/11/29
 */
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 角色权限
     *
     * @param roleId 角色id
     * @return {@link List<PermissionDO>}
     */
    List<PermissionDO> rolePermission(String roleId);
}
