package com.pinai.rcs.converter;

import com.pinai.rcs.netty.reply.VehicleAmrMsgBeanPojo;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface VehicleMsgBeanConverter {

    VehicleMsgBeanConverter INSTANCE = Mappers.getMapper(VehicleMsgBeanConverter.class);

    VehicleMsgBean amrMsgConverter(VehicleAmrMsgBeanPojo.VehicleAmrMsgBean pojo);

}
