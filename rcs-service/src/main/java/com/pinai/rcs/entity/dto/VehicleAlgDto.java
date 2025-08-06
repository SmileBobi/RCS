package com.pinai.rcs.entity.dto;

import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.netty.reply.Coordinate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 算法使用的车辆信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VehicleAlgDto implements Serializable {

    private String vehicleId;

    private String state;

    private String shelfId;

    private String shelfQrCode;

    private String realState;

    private Integer angle;

    private Integer velocity;

    /**
     * 真实x坐标
     */
    private Integer x;

    /**
     * 真实y坐标
     */
    private Integer y;

    /**
     * 对应点信息
     */
    private PointDO pointInfo;

    private String taskId;

    private String subTaskId;

    private List<Coordinate> path;

    /**
     * 在路径中经过的点
     */
    private Integer passCount;

    private String deviceType;

}
