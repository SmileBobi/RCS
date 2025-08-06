package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 角色
 *
 * @author pinai
 * @date 2021/11/29
 */
@Data
@TableName("t_sys_role")
public class Role implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String roleId;

    private String roleName;

    private String roleKey;

    /**
     * 角色启用状态：0->启用；1->禁用
     */
    private String status;

    private String description;

}
