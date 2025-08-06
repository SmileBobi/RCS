package com.pinai.rcs.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.constant.CacheableKeyConstant;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.UserResponseCode;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.UserQueryDTO;
import com.pinai.rcs.helper.IdGenerator;
import com.pinai.rcs.repository.UserRepository;
import com.pinai.rcs.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 用户服务impl
 *
 * @author pinai
 * @date 2021/11/29
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IdGenerator idGenerator;

    @Override
    public synchronized User createUser(User user) {
        User userByName = userRepository.getUserByUserName(user.getUserName());
        if (ObjectUtil.isNotNull(userByName)) {
            throw new BusinessException(UserResponseCode.USER_NAME_EXIST, user.getUserName());
        }
        user.setCreateDate(DateUtil.date());
        user.setUserId(idGenerator.generateUserId());
        user.setPassword(PASSWORD_ENCODER.encode(user.getPassword()));
        return userRepository.addUser(user) ? user : null;
    }

    @Override
    public synchronized User updateUser(User user) {
        User userByName = userRepository.getUserByUserName(user.getUserName());
        if (ObjectUtil.isNotNull(userByName) && (!userByName.getUserId().equals(user.getUserId()))) {
            throw new BusinessException(UserResponseCode.USER_NAME_EXIST, user.getUserName());
        }
        if (StrUtil.isNotBlank(user.getPassword())) {
            user.setPassword(PASSWORD_ENCODER.encode(user.getPassword()));
        }
        boolean result = userRepository.updateUser(user);
        if (result) {
            StpUtil.logout(user.getUserId());
            return user;
        }
        return null;
    }

    @Override
    public boolean delUser(String userId) {
        boolean result = userRepository.delete(userId);
        if (result) {
            //移除登录
            StpUtil.logout(userId);
        }
        return result;
    }

    @Override
    @Cacheable(value = CacheableKeyConstant.USER_ROLE, key = "#userId")
    public List<Role> getRoleListByUserId(String userId) {
        List<Role> roleList = userRepository.getRoleListByUserId(userId);
        return CollUtil.isEmpty(roleList) ? Collections.EMPTY_LIST : roleList;
    }

    @Override
    public PageResult<User> pageQuery(UserQueryDTO queryDTO) {
        IPage<User> result = userRepository.pageQuery(queryDTO);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public User getUserByUserName(String userName) {
        return userRepository.getUserByUserName(userName);
    }
}
