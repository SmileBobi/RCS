package com.pinai.rcs.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.dto.RolePermissionInfoDTO;
import com.pinai.rcs.entity.dto.RoleQueryDTO;

import java.util.List;

/**
 * 角色库
 *
 * @author pinai
 * @date 2021/12/13
 */
public interface RoleRepository {

    /**
     * 插入
     *
     * @param role 角色
     * @return {@link Role}
     */
    boolean insert(Role role);

    /**
     * 得到角色的许可关系
     *
     * @param roleId 角色id
     * @return {@link List<PermissionDO>}
     */
    List<PermissionDO> getRolePermissionRelation(String roleId);

    /**
     * 列表
     *
     * @return {@link List<Role>}
     */
    List<Role> list();

    /**
     * 页面查询
     *
     * @param dto dto
     * @return {@link IPage<Role>}
     */
    IPage<Role> pageQuery(RoleQueryDTO dto);

    /**
     * 更新
     *
     * @param role 角色
     * @return boolean
     */
    boolean update(Role role);

    /**
     * 删除角色
     *
     * @param roleId 角色id
     * @return boolean
     */
    boolean delRole(String roleId);

}
