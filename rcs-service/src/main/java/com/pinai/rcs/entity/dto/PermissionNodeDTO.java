package com.pinai.rcs.entity.dto;

import com.pinai.rcs.entity.db.PermissionDO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 权限菜单节点
 *
 * @author pinai
 * @date 2021/12/08
 */
@Data
public class PermissionNodeDTO implements Serializable {
    private String permissionId;

    private String title;

    private String name;

    private String parentId;

    private Integer sort;

    private String path;

    private String icon;

    private String type;

    private String status;

    private List<PermissionNodeDTO> children;
}
