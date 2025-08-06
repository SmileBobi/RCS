package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_vehicle_model")
public class VehicleManufactor {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String manufactorName;
}
