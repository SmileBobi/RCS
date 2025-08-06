package com.pinai.rcs.service;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.dto.PermissionNodeDTO;
import com.pinai.rcs.entity.dto.PermissionQueryDTO;

import java.util.List;

public interface PermissionService extends IService<PermissionDO> {

    /**
     * 添加权限
     *
     * @param permissionDO 允许做
     * @return boolean
     */
    boolean addPermission(PermissionDO permissionDO);

    /**
     * 让树
     *
     * @return {@link List<PermissionNodeDTO>}
     */
    List<PermissionNodeDTO> getTree();


    /**
     * 删除权限
     *
     * @param permissionId 权限id
     * @return boolean
     */
    boolean deletePermission(String permissionId);

    /**
     * 更新许可
     *
     * @param permissionDO 允许做
     * @return boolean
     */
    boolean updatePermission(PermissionDO permissionDO);

    /**
     * 页面查询
     *
     * @param dto dto
     * @return {@link PageResult<PermissionDO>}
     */
    PageResult<PermissionDO> pageQuery(PermissionQueryDTO dto);


    /**
     * 排除目录列表
     *
     * @return {@link List<PermissionDO>}
     */
    List<PermissionDO> excludeDirectoryList();
}
