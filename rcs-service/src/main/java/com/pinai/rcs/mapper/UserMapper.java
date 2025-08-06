package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.db.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 用户映射器
 *
 * @author pinai
 * @date 2021/11/30
 */
public interface UserMapper extends BaseMapper<User> {
    /**
     * 选择角色的用户id列表
     *
     * @param userId 用户id
     * @return {@link List<Role>}
     */
    List<Role> selectRoleListByUserId(String userId);
}
