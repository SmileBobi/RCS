package com.pinai.rcs.service;

import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.UserInfoDTO;
import com.pinai.rcs.entity.dto.UserQueryDTO;

import java.util.List;

/**
 * 用户服务
 *
 * @author pinai
 * @date 2021/12/13
 */
public interface UserService {

    /**
     * 创建用户
     *
     * @param user 用户
     * @return boolean
     */
    User createUser(User user);

    /**
     * 更新用户
     *
     * @param user 用户
     * @return boolean
     */
    User updateUser(User user);

    /**
     * 德尔用户
     *
     * @param userId 用户id
     * @return boolean
     */
    boolean delUser(String userId);

    /**
     * 通过用户id获取角色列表
     *
     * @param userId 用户id
     * @return {@link List<Role>}
     */
    List<Role> getRoleListByUserId(String userId);

    /**
     * 页面查询
     *
     * @param queryDTO 查询dto
     * @return {@link PageResult<User>}
     */
    PageResult<User> pageQuery(UserQueryDTO queryDTO);

    /**
     * 获取用户的用户名
     *
     * @param userName 用户名
     * @return {@link User}
     */
    User getUserByUserName(String userName);
}
