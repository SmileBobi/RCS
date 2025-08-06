package com.pinai.rcs.entity.dto;

import com.pinai.rcs.entity.db.PermissionDO;
import lombok.Data;

import java.util.List;

/**
 * 角色权限信息dto
 *
 * @author pinai
 * @date 2021/12/01
 */
@Data
public class RolePermissionInfoDTO {

    private String roleId;

    private String roleKey;

    private String roleName;

    private List<PermissionDO> permissionDOList;
}
