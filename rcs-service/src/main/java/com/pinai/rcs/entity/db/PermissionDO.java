package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 允许做
 * 权限
 *
 * @author pinai
 * @date 2021/12/01
 */
@TableName(value = "t_sys_permission")
@Data
public class PermissionDO implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String permissionId;

    private String title;

    private String name;

    private String parentId;

    private Integer sort;

    private String path;

    private String icon;

    private String type;

    private String status;

    private Date createTime;

    private Date updateTime;

    private String createBy;

    private String updateBy;
}
