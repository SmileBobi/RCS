package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.netty.reply.Coordinate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@ApiModel("测试AGV直接发送命令")
@Data
public class VehicleInstructionTaskReq extends AbstractRestRequest {

    /**
     * 车辆ID
     */
    @NotNull
    @NotEmpty
    @ApiModelProperty(value = "车辆ID", required = true)
    private String vehicleId;


    @NotNull
    @NotEmpty
    @ApiModelProperty(value = "指令操作码：移动", required = true)
    private String operationCode;

    @ApiModelProperty(value = "发送移动指令、请先发送路径集合点、路径集合:[{x:1,y:2},{x:2,y:2}]", required = true)
    private List<Coordinate> steps;


    /**
     * 目标位置坐标 X（安全移动的 x 坐标）
     */
    @ApiModelProperty(value = "x")
    private int x;

    /**
     * 目标位置坐标 Y（安全移动的 y 坐标）
     */
    @ApiModelProperty(value = "y")
    private int y;
}
