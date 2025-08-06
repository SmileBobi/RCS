package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@TableName("t_sys_dict")
@Data
public class SysDict {

    @TableId(type = IdType.AUTO)
    private long id;

    private String dictCode;

    private String dictName;

    private String description;

    private int delFlag;

    private String createUser;

    private Date createTime;

    private String updateUser;

    private Date updateTime;
}
