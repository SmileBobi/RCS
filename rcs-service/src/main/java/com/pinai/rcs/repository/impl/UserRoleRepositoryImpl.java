package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.entity.db.UserRole;
import com.pinai.rcs.mapper.UserRoleMapper;
import com.pinai.rcs.repository.UserRoleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户角色库
 *
 * @author pinai
 * @date 2021/11/30
 */

@Repository
@Slf4j
public class UserRoleRepositoryImpl implements UserRoleRepository {

    @Resource
    private UserRoleMapper userRoleMapper;

    @Override
    public boolean delRelation(String userId) {
        LambdaQueryWrapper<UserRole> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(UserRole::getUserId, userId);
        return userRoleMapper.delete(wrapper) > 0 ? Boolean.TRUE : Boolean.FALSE;
    }

    @Override
    public boolean addRelation(UserRole userRole) {
        return userRoleMapper.insert(userRole) == 1 ? Boolean.TRUE : Boolean.FALSE;
    }
}
