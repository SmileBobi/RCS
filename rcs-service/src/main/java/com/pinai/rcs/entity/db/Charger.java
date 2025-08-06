package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@TableName("t_charger")
@Data
public class Charger {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String chargerId;

    private String chargerName;

    private String serialNum;

    private Long pointId;

    /**
     * 状态：00：工作中（正在充电）；01：空闲；02：异常;03:待充电(已安排充电对接的小车,正在路上);04 关机;禁用状态下: 05 正常;06 报废
     */
    private String state;

    private Long forceTime;

    /**
     * 模型
     */
    private String model;

    /**
     * 取向
     */
    private String orientation;

    private String deviceType;

    /**
     * 地图id
     */
    private Long mapId;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;


    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date updateTime;
}
