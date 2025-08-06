package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@TableName("t_charger_queue")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChargerQueue {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 车辆id
     */
    private String vehicleId;

    /**
     * 充电桩id
     */
    private String chargerId;

    /**
     * 充电优先级
     */
    private String priority;

    /**
     * 电量
     */
    private double kwh;

    /**
     * 任务状态：1：充电中 2：待充电 3:待释放
     */
    private String taskStatus;

    /**
     * 任务时长
     */
    private String taskTime;

    /**
     * 任务开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date startTime;

    /**
     * 任务结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date endTime;

    /**
     * 是否置顶: 1 置顶 、2 未置顶
     */
    private String isTop;

    /**
     * 是否手动:1 ：手动 2：未手动
     */
    private String isManual;

    /**
     * 设备类型【1-AGV；2-AMR】
     */
    private String deviceType;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;


    @TableLogic
    private String deleteFlag;
}
