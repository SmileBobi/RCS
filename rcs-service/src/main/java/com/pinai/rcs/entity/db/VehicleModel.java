package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@TableName("t_vehicle_model")
@EqualsAndHashCode(callSuper = false)
public class VehicleModel implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String modelName;

    private Long manufactorId;

    private String adapterName;

}
