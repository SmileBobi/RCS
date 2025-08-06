package com.pinai.rcs.repository.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.dto.RoleQueryDTO;
import com.pinai.rcs.mapper.RoleMapper;
import com.pinai.rcs.repository.RoleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * 角色库impl
 *
 * @author pinai
 * @date 2021/12/01
 */
@Repository
@Slf4j
public class RoleRepositoryImpl implements RoleRepository {

    @Resource
    private RoleMapper roleMapper;

    /**
     * insert
     *
     * @param role 角色
     * @return {@link Role}
     */
    @Override
    public boolean insert(Role role) {
        return roleMapper.insert(role) > 0 ? Boolean.TRUE : Boolean.FALSE;
    }

    @Override
    public boolean update(Role role) {
        LambdaUpdateWrapper<Role> update = Wrappers.lambdaUpdate();
        update.eq(Role::getRoleId, role.getRoleId());
        update.set(StrUtil.isNotBlank(role.getRoleKey()), Role::getRoleKey, role.getRoleKey());
        update.set(StrUtil.isNotBlank(role.getRoleName()), Role::getRoleName, role.getRoleName());
        update.set(StrUtil.isNotBlank(role.getStatus()), Role::getStatus, role.getStatus());
        update.set(StrUtil.isNotBlank(role.getDescription()), Role::getDescription, role.getDescription());
        return roleMapper.update(role, update) > 0;
    }

    @Override
    public boolean delRole(String roleId) {
        LambdaUpdateWrapper<Role> del = Wrappers.lambdaUpdate();
        del.eq(Role::getRoleId, roleId);
        del.set(Role::getStatus, "1");
        return roleMapper.delete(del) > 0;
    }

    @Override
    public List<PermissionDO> getRolePermissionRelation(String roleId) {
        List<PermissionDO> rolePermission = roleMapper.rolePermission(roleId);
        log.info("role Permission:{}", rolePermission);
        return rolePermission;
    }

    @Override
    public List<Role> list() {
        LambdaQueryWrapper<Role> wrapper = Wrappers.lambdaQuery();
        return roleMapper.selectList(wrapper);
    }

    @Override
    public IPage<Role> pageQuery(RoleQueryDTO dto) {
        LambdaQueryWrapper<Role> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StrUtil.isNotBlank(dto.getRoleName()), Role::getRoleName, dto.getRoleName());
        wrapper.eq(StrUtil.isNotBlank(dto.getStatus()), Role::getStatus, dto.getStatus());
        wrapper.orderByAsc(Role::getRoleId);
        return roleMapper.selectPage(new Page<>(dto.getPageNo(), dto.getPageSize()), wrapper);
    }
}
