package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VehicleNumDto {
    /**
     *车辆总数
     */
    private Integer total;

    /**
     *工作车辆
     */
    private Integer executionCar;

    /**
     *空闲车辆
     */
    private Integer freeCar;

    /**
     *充电车辆
     */
    private Integer chargeCar;

    /**
     *待充电车辆
     */
    private Integer needChargingCar;

    /**
     *维护车辆
     */
    private Integer maintain;

    /**
     *待维护车辆
     */
    private Integer needMaintain;
}
