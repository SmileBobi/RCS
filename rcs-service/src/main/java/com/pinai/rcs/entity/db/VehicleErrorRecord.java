package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.io.Serializable;

/**
 * (TVehicleErrorRecord)实体类
 *
 * @author makejava
 * @since 2021-12-03 14:02:36
 */
@Data
@TableName("t_vehicle_error_record")
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
public class VehicleErrorRecord implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 任务id t_task.task_id
     */
    private String taskId;
    /**
     * 任务类型 t_task.task_type
     */
    private String taskType;
    /**
     * 小车ID t_vehicle.vehicle_id
     */
    private String vehicleId;
    /**
     * 车辆类型 t_vehicle.device_type
     */
    private String deviceType;
    /**
     * 异常id t_vehicle_error.id
     */
    private Long errorId;
    /**
     * 查看 0 已查看 1 未查看
     */
    private Integer check;
    /**
     * 异常状态 0 已解决 1 未解决
     */
    private Integer state;
    /**
     * 解决方案
     */
    private String solution;
    /**
     * 创建用户
     */
    private String createUser;
    /**
     * 处理用户
     */
    private String handleUser;
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
    /**
     * 结束时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date endTime;
}
