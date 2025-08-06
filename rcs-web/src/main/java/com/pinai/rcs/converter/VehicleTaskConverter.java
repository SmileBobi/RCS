package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.AmrCommodityDto;
import com.pinai.rcs.entity.dto.AmrShelfInfoDto;
import com.pinai.rcs.entity.dto.AmrTaskReceiveDto;
import com.pinai.rcs.entity.req.*;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 车辆任务转换器
 *
 * @author pinai
 * @date 2021/11/18
 */
@Mapper(componentModel = "spring")
public interface VehicleTaskConverter {

    VehicleTaskConverter INSTANCE = Mappers.getMapper(VehicleTaskConverter.class);

    /**
     * 移动小车任务转换器
     *
     * @param vehicleTaskReq 车辆任务要求
     * @return {@link VehicleSubTaskPO}
     */
    VehicleSubTaskPO agvTaskConverterTask(AgvVehicleTaskReq vehicleTaskReq);

    /**
     * 子任务货物信息
     *
     * @param taskGoodsInfoReq 任务物品信息点播
     * @return {@link AmrCommodityDto}
     */
    @Mappings({@Mapping(source = "amrShelfInfo", target = "amrShelfInfoDto")})
    AmrCommodityDto SubTaskGoodsInfoReqToDto(SubTaskGoodsInfoReq taskGoodsInfoReq);

    /**
     * amr任务转换器
     *
     * @param vehicleTaskReq 车辆任务要求
     * @return {@link VehicleSubTaskPO}
     */
    @Mappings({@Mapping(target = "amrCommodityDtoList", source = "goodsInfoList")})
    VehicleSubTaskPO amrTaskConverterTask(AmrVehicleTaskReq vehicleTaskReq);
}
