package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.utils.ParamUtil;
import com.pinai.rcs.constant.AgvVehicleOperationEnum;
import com.pinai.rcs.netty.reply.Coordinate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 自主移动小车指令
 *
 * @author pinai
 * @date 2021/11/25
 */
@Data
@ApiModel("AGV指令参数")
public class AgvInstructionReq extends AbstractRestRequest {

    @ApiModelProperty(value = "车辆编号不能为空")
    @NotEmpty
    private String vehicleId;

    @ApiModelProperty(value = "指令码：")
    private String instructionCode;

    @ApiModelProperty(value = "x")
    private int x;

    @ApiModelProperty(value = "y")
    private int y;

    @ApiModelProperty(value = "ROUTE发送路径集合")
    private List<Coordinate> steps;

    /**
     * 充电口方向
     */
    @ApiModelProperty(value = "CHARGE:需要指定充电口方向")
    private int evChargeDirection;

    /**
     * 货架二维码
     */
    @ApiModelProperty(value = "PUTWN || LIFTUP：需要货架二维码")
    private String qrCode;

    @Override
    public void checkInput() {
        super.checkInput();
        AgvVehicleOperationEnum code = AgvVehicleOperationEnum.getEnumByCode(this.instructionCode);
        ParamUtil.notNull(code, "非法的指令码");
    }
}
