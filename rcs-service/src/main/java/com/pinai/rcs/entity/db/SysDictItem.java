package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("t_sys_dict_item")
public class SysDictItem {

    @TableId(type = IdType.AUTO)
    private long id;

}
