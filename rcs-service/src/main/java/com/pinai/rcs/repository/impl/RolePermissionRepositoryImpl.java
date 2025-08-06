package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.entity.db.RolePermission;
import com.pinai.rcs.entity.db.UserRole;
import com.pinai.rcs.mapper.RolePermissionMapper;
import com.pinai.rcs.repository.RolePermissionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 角色权限库impl
 *
 * @author pinai
 * @date 2021/12/03
 */
@Service
@Slf4j
public class RolePermissionRepositoryImpl implements RolePermissionRepository {

    @Resource
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public boolean delRelation(String roleId) {
        LambdaQueryWrapper<RolePermission> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(RolePermission::getRoleId, roleId);
        return rolePermissionMapper.delete(wrapper) > 0 ? Boolean.TRUE : Boolean.FALSE;
    }

    @Override
    public boolean delPermissionBindRole(String permissionId) {
        LambdaQueryWrapper<RolePermission> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(RolePermission::getPermissionId, permissionId);
        return rolePermissionMapper.delete(wrapper) > 0 ? Boolean.TRUE : Boolean.FALSE;
    }

    @Override
    public boolean addRelation(RolePermission rolePermission) {
        return rolePermissionMapper.insert(rolePermission) == 1 ? Boolean.TRUE : Boolean.FALSE;
    }
}
