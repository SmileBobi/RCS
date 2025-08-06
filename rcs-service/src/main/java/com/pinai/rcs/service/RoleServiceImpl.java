package com.pinai.rcs.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.constant.CacheableKeyConstant;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.dto.RolePermissionInfoDTO;
import com.pinai.rcs.entity.dto.RoleQueryDTO;
import com.pinai.rcs.helper.IdGenerator;
import com.pinai.rcs.mapper.RoleMapper;
import com.pinai.rcs.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 角色服务impl
 *
 * @author pinai
 * @date 2021/12/01
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private IdGenerator idGenerator;

    @Override
    public Role createRole(Role role) {
        role.setRoleId(idGenerator.generateRoleId());
        roleRepository.insert(role);
        return role;
    }

    @Override
    @CacheEvict(value = CacheableKeyConstant.ROLE_PERMISSION, key = "#role.roleId")
    public boolean updateRole(Role role) {
        return roleRepository.update(role);
    }

    @Override
    @CacheEvict(value = CacheableKeyConstant.ROLE_PERMISSION, key = "#roleId")
    public boolean delRole(String roleId) {
        return roleRepository.delRole(roleId);
    }

    @Override
    @Cacheable(value = CacheableKeyConstant.ROLE_PERMISSION, key = "#roleId")
    public List<PermissionDO> getRolePermissionRelation(String roleId) {
        return roleRepository.getRolePermissionRelation(roleId);
    }

    @Override
    public List<Role> roleList() {
        return roleRepository.list();
    }

    @Override
    public PageResult<Role> pageQuery(RoleQueryDTO dto) {
        IPage<Role> page = roleRepository.pageQuery(dto);
        return new PageResult<>(page.getTotal(), page.getRecords());
    }
}
