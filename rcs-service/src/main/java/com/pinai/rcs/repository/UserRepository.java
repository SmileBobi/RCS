package com.pinai.rcs.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.UserQueryDTO;

import java.util.List;
import java.util.Set;

public interface UserRepository {
    /**
     * 添加用户
     *
     * @param user 用户
     * @return boolean
     */
    boolean addUser(User user);

    /**
     * 更新用户
     *
     * @param user 用户
     * @return boolean
     */
    boolean updateUser(User user);

    /**
     * 删除
     *
     * @param userId 用户id
     * @return boolean
     */
    boolean delete(String userId);

    /**
     * 按用户名获取用户
     *
     * @param name 的名字
     * @return {@link User}
     */
    User getUserByUserName(String name);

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
     * @return {@link IPage<User>}
     */
    IPage<User> pageQuery(UserQueryDTO queryDTO);
}
