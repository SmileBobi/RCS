package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.PermissionDO;

import java.util.List;

/**
 * 允许存储库
 *
 * @author pinai
 * @date 2021/12/13
 */
public interface PermissionRepository {

    /**
     * 通过权限id获取子级
     *
     * @param permissionId 权限id
     * @return {@link List<PermissionDO>}
     */
    List<PermissionDO> findChildByPermissionId(String permissionId);

    /**
     * 更新许可
     *
     * @param permissionDO 允许做
     * @return boolean
     */
    boolean updatePermission(PermissionDO permissionDO);

    /**
     * 排除目录内容
     *
     * @return {@link List<PermissionDO>}
     */
    List<PermissionDO> excludeDirectoryContents();

    /**
     * 找到许可信息通过id
     *
     * @param permissionId 权限id
     * @return {@link PermissionDO}
     */
    PermissionDO findPermissionInfoById(String permissionId);
}
