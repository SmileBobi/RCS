package com.pinai.rcs.converter;

import com.pinai.rcs.entity.dto.AmrInstructionIssuedDto;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 车辆任务转换器
 *
 * @author pinai
 * @date 2021/11/17
 */
@Mapper(componentModel = "spring")
public interface VehicleInstructionTaskConverter {

    VehicleInstructionTaskConverter INSTANCE = Mappers.getMapper(VehicleInstructionTaskConverter.class);

    /**
     * 指令转换任务
     *
     * @param operation 操作
     * @return {@link VehicleSubTaskPO}
     */
    @Mappings({
            @Mapping(source = "agvId", target = "vehicleId"),
            @Mapping(source = "operationCode", target = "generalType"),
            @Mapping(source = "qrCode", target = "shelfQrCode"),
            @Mapping(source = "evChargeDirection", target = "chargingOrientation"),
    })
    VehicleSubTaskPO agvInstructionConversionTask(VehicleOperationFeedback operation);

    /**
     * 指令转换任务
     *
     * @param operation 操作
     * @return {@link VehicleSubTaskPO}
     */
    @Mappings({
            @Mapping(source = "amrId", target = "vehicleId"),
            @Mapping(source = "operationCode", target = "generalType"),
            @Mapping(source = "pointName", target = "amrPointName"),
    })
    VehicleSubTaskPO amrInstructionConversionTask(AmrInstructionIssuedDto operation);
}
