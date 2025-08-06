package com.pinai.rcs.netty.reply;

import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.dto.AmrCommodityDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jboss.marshalling.SerializabilityChecker;

import java.io.Serializable;
import java.util.List;

/**
 * 车辆子任务
 *
 * @author pinai
 * @date 2021/06/28
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VehicleSubTaskPO implements Serializable {

    /**
     * 车辆标识
     */
    private String vehicleId;

    /**
     * 设备类型
     */
    private DeviceTypeEnum deviceTypeEnum;

    /**
     * 操作id
     */
    private String operationId;
    /**
     * 任务序列号，从0开始
     */
    private String index;

    /**
     * 该点属于哪一个移动任务
     */
    private String belongIndex;

    /**
     * 操作类型:移动，顶起，放下,验证等
     */
    private String generalType;

    /**
     * 旋转方向，左或者右
     */
    private String rotationPoint;

    /**
     * 旋转角度,目标朝向
     */
    private String rotationAngle;

    /**
     * 货架二维码，校验需要
     */
    private String shelfQrCode;

    /**
     * 坐标点信息
     */
    private PointDO pointDO;

    /**
     * x坐标
     */
    private int x;

    /**
     * y坐标
     */
    private int y;


    /**
     * 移动任务终点x坐标
     */
    private int targetX;

    /**
     * 移动任务终点y坐标
     */
    private int targetY;

    /**
     * 移动任务起点x坐标
     */
    private int startingX;

    /**
     * 移动任务起点y坐标
     */
    private int startingY;

    /**
     * 充电插头朝向
     */
    private int chargingOrientation;

    /**
     * 路径id
     */
    private List<Coordinate> steps;

    /**
     * 接收到任务的时间
     */
    private String startTime;

    /**
     * uuid
     */
    private String uuid;

    /**
     * 任务状态
     */
    private String taskState;

    /**
     * 目标位置方向Theta（安全移动的角度）
     */
    private double theta;

    /**
     * amr点名称
     */
    private String amrPointName;

    /**
     * Amr商品信息列表
     */
    private List<AmrCommodityDto> amrCommodityDtoList;
}
