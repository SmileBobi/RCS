package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@TableName("t_amr_charger")
@Data
public class AmrCharger {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 地图id
     */
    private Long mapId;

    private Long pointId;

    private String chargerId;

    private String chargerName;

    /**
     * 启用状态：00：工作中（正在充电）；01：空闲；02：异常;03:待充电(已安排充电对接的小车,正在路上);04 关机;禁用状态下: 05 正常;06 报废
     */
    private String state;

    /**
     * 强制退出限定阈值。单位 min
     */
    private Long forceTime;

    /**
     * 充电桩型号
     */
    private String model;

    /**
     * 方向
     */
    private String orientation;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date updateTime;

}
