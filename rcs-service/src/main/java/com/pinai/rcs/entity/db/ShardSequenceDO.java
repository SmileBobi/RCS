package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@TableName(value = "t_sys_sequence")
@Data
public class ShardSequenceDO {

    private String name;

    private Long value;

    private Date updateTime;

}
