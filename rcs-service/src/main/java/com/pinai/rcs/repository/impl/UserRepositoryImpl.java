package com.pinai.rcs.repository.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pinai.rcs.constant.UnifiedStatusAndDelFlagConstant;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.UserQueryDTO;
import com.pinai.rcs.mapper.UserMapper;
import com.pinai.rcs.repository.UserRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

@Repository
public class UserRepositoryImpl implements UserRepository {

    @Resource
    private UserMapper userMapper;

    @Override
    public boolean addUser(User user) {
        return userMapper.insert(user) == 1;
    }

    @Override
    public boolean updateUser(User user) {
        LambdaUpdateWrapper<User> update = Wrappers.lambdaUpdate();
        update.eq(User::getUserId, user.getUserId());
        update.set(StrUtil.isNotBlank(user.getUserName()), User::getUserName, user.getUserName());
        update.set(StrUtil.isNotBlank(user.getMobile()), User::getMobile, user.getMobile());
        update.set(StrUtil.isNotBlank(user.getNickName()), User::getNickName, user.getNickName());
        update.set(StrUtil.isNotBlank(user.getPosition()), User::getPosition, user.getPosition());
        return userMapper.update(user, update) == 1;
    }

    @Override
    public User getUserByUserName(String name) {
        LambdaQueryWrapper<User> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(User::getUserName, name);
        return userMapper.selectOne(wrapper);
    }

    @Override
    public List<Role> getRoleListByUserId(String userId) {
        return userMapper.selectRoleListByUserId(userId);
    }

    @Override
    public IPage<User> pageQuery(UserQueryDTO queryDTO) {
        LambdaQueryWrapper<User> wrapper = Wrappers.lambdaQuery();
        wrapper.select(
                User::getUserId, User::getUserName, User::getNickName, User::getStatus,
                User::getMobile, User::getPosition, User::getCreateDate);
        wrapper.eq(User::getDelFlag, UnifiedStatusAndDelFlagConstant.DEL_FLAG_NO_DELETE);
        wrapper.like(StrUtil.isNotBlank(queryDTO.getUserName()), User::getUserName, queryDTO.getUserName());
        wrapper.like(StrUtil.isNotBlank(queryDTO.getNickName()), User::getNickName, queryDTO.getNickName());
        wrapper.orderByAsc(User::getUserId);
        Page<User> page = new Page(queryDTO.getPageNo(), queryDTO.getPageSize());
        return userMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean delete(String userId) {
        LambdaUpdateWrapper<User> update = Wrappers.lambdaUpdate();
        update.eq(User::getUserId, userId);
        update.set(User::getDelFlag, UnifiedStatusAndDelFlagConstant.DEL_FLAG_DELETE);
        return userMapper.update(null, update) == 1 ? Boolean.TRUE : Boolean.FALSE;
    }
}
