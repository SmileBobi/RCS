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
 * (TVehicleError)实体类
 *
 * @author makejava
 * @since 2021-12-03 14:02:24
 */
@Data
@TableName("t_vehicle_error")
@AllArgsConstructor
@NoArgsConstructor
public class VehicleError implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 异常编号
     */
    private String errorCode;
    /**
     * 异常类型
     */
    private String errorType;
    /**
     * 异常原因
     */
    private String errorDetails;
    /**
     * 异常等级0 无关紧要,1 低,2 中,3 高,4 紧急
     */
    private Integer errorGrade;
    /**
     * 创建用户
     */
    private String createUser;
    /**
     * 修改用户
     */
    private String updateUser;
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date updateTime;
}
