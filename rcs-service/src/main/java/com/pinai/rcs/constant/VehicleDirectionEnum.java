package com.pinai.rcs.constant;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 小车方向
 */
@Getter
@AllArgsConstructor
public enum VehicleDirectionEnum {
    UP("9000","向上"),
    DOWN("-9000","向下"),
    RIGHT("0","向右"),
    TURN_LEFT_LEFT("18000","左转向左"),
    TURN_RIGHT_LEFT("-18000","右转向左"),
    TRANSVERSE("transverse","橫向"),
    VERTICAL("vertical","竖向")
    ;

    private String directionType;
    private String description;

    /**
     * 判断方向
     * @param angle
     * @return
     */
    public static VehicleDirectionEnum judgeDirection(Integer angle){
        int value = Math.abs(angle);

        if((Math.abs(Integer.parseInt(VehicleDirectionEnum.UP.getDirectionType())) - value) < 4500){
            return VehicleDirectionEnum.VERTICAL;
        }

        if((Math.abs(Integer.parseInt(VehicleDirectionEnum.TURN_LEFT_LEFT.getDirectionType())) - value) <= 4500){
            return VehicleDirectionEnum.TRANSVERSE;
        }

        if((Math.abs(Integer.parseInt(VehicleDirectionEnum.RIGHT.getDirectionType())) - value) <= 4500){
            return VehicleDirectionEnum.TRANSVERSE;
        }

        return null;
    }


}
