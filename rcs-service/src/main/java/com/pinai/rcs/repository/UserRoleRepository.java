package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.db.UserRole;

import java.util.List;

/**
 * 用户角色库
 *
 * @author pinai
 * @date 2021/11/30
 */
public interface UserRoleRepository {

    /**
     * 德尔res
     *
     * @param userId 用户id
     * @return boolean
     */
    boolean delRelation(String userId);


    /**
     * 添加关系
     *
     * @param userRole 用户角色
     * @return boolean
     */
    boolean addRelation(UserRole userRole);
}
