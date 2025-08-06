package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 权限
 *
 * @author pinai
 * @date 2021/12/01
 */
@TableName(value = "t_sys_role_permission")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermission {

    private String permissionId;

    private String roleId;
}
