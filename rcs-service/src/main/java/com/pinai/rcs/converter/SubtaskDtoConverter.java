package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.SubtaskGoodsInfo;
import com.pinai.rcs.entity.dto.AmrCommodityDto;
import com.pinai.rcs.entity.dto.SubTaskGoodsInfoDto;
import com.pinai.rcs.entity.dto.AmrSubTaskReceiveDto;
import com.pinai.rcs.entity.dto.SubTaskQueryResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SubtaskDtoConverter {

    SubtaskDtoConverter INSTANCE = Mappers.getMapper(SubtaskDtoConverter.class);

    SubTaskDO amrSubtaskDtoToDO(AmrSubTaskReceiveDto amrSubTaskReceiveDto, @MappingTarget SubTaskDO subTaskDO);

    SubtaskGoodsInfo subTaskGoodsInfoDtoToDo(SubTaskGoodsInfoDto subTaskGoodsInfoDto);

    @Mappings({@Mapping(target = "amrShelfInfoDto", source = "amrShelfInfo")})
    AmrCommodityDto subTaskGoodsInfoToAmrCommodityDto(SubtaskGoodsInfo subtaskGoodsInfo);

    List<AmrCommodityDto> subTaskGoodsInfoListToAmrCommodityDto(List<SubtaskGoodsInfo> subtaskGoodsInfos);

    List<SubtaskGoodsInfo> subTaskGoodsInfoListDtoToDo(List<SubTaskGoodsInfoDto> subTaskGoodsInfoDtoList);

    SubTaskQueryResult subTaskQueryDoToDto(SubTaskDO subTaskDO);

}
