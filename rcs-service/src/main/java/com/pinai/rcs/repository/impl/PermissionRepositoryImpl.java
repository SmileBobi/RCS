package com.pinai.rcs.repository.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.constant.PermissionEnum;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.mapper.PermissionMapper;
import com.pinai.rcs.repository.PermissionRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * 许可库impl
 *
 * @author pinai
 * @date 2021/12/13
 */
@Repository
public class PermissionRepositoryImpl implements PermissionRepository {

    @Resource
    private PermissionMapper permissionMapper;

    @Override
    public List<PermissionDO> findChildByPermissionId(String permissionId) {
        LambdaQueryWrapper<PermissionDO> wrapper = Wrappers.lambdaQuery(new PermissionDO());
        wrapper.eq(PermissionDO::getParentId, permissionId);
        return permissionMapper.selectList(wrapper);
    }

    @Override
    public boolean updatePermission(PermissionDO permissionDO) {
        LambdaUpdateWrapper<PermissionDO> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(PermissionDO::getPermissionId, permissionDO.getPermissionId());
        wrapper.set(StrUtil.isNotBlank(permissionDO.getParentId()), PermissionDO::getParentId, permissionDO.getParentId());
        wrapper.set(StrUtil.isNotBlank(permissionDO.getTitle()), PermissionDO::getTitle, permissionDO.getTitle());
        wrapper.set(StrUtil.isNotBlank(permissionDO.getName()), PermissionDO::getName, permissionDO.getName());
        wrapper.set(StrUtil.isNotBlank(permissionDO.getPath()), PermissionDO::getPath, permissionDO.getPath());
        wrapper.set(StrUtil.isNotBlank(permissionDO.getStatus()), PermissionDO::getStatus, permissionDO.getStatus());
        wrapper.set(StrUtil.isNotBlank(permissionDO.getType()), PermissionDO::getType, permissionDO.getType());
        wrapper.set(PermissionDO::getSort, permissionDO.getSort());
        wrapper.set(PermissionDO::getUpdateTime, DateUtil.date());
        return permissionMapper.update(null, wrapper) > 0 ? Boolean.TRUE : Boolean.FALSE;
    }

    @Override
    public List<PermissionDO> excludeDirectoryContents() {
        LambdaQueryWrapper<PermissionDO> wrapper = Wrappers.lambdaQuery(new PermissionDO());
        wrapper.ne(PermissionDO::getType, PermissionEnum.CATALOGUE.getType());
        return permissionMapper.selectList(wrapper);
    }

    @Override
    public PermissionDO findPermissionInfoById(String permissionId) {
        LambdaQueryWrapper<PermissionDO> wrapper = Wrappers.lambdaQuery(new PermissionDO());
        wrapper.eq(PermissionDO::getPermissionId, permissionId);
        return permissionMapper.selectOne(wrapper);
    }
}
