package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.dto.ShelfDrawDto;
import com.pinai.rcs.entity.dto.ShelfQueryDto;
import com.pinai.rcs.netty.reply.Coordinate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ShelfQueryDtoConverter {

    ShelfQueryDtoConverter INSTANCE = Mappers.getMapper(ShelfQueryDtoConverter.class);

    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "shelfCode", source = "shelfCode"),
            @Mapping(target = "warehouseId", source = "warehouseId"),
            @Mapping(target = "mapId", source = "mapId"),
            @Mapping(target = "pointId", source = "pointId"),
            @Mapping(target = "state", source = "state"),
            @Mapping(target = "type", source = "type"),
            @Mapping(target = "direction", source = "direction"),
            @Mapping(target = "qrCode", source = "qrCode"),
            @Mapping(target = "creater", source = "creater"),
            @Mapping(target = "enabled", source = "enabled"),
            @Mapping(target = "realShelf", source = "realShelf")
    })
    ShelfQueryDto shelfToShelfQueryDto(Shelf shelf);

    @Mappings({
            @Mapping(target = "id",source = "shelf.id"),
            @Mapping(target = "pointId",source = "shelf.pointId"),
            @Mapping(target = "x",source = "shelfPoint.x"),
            @Mapping(target = "y",source = "shelfPoint.y"),
            @Mapping(target = "length",source = "pointDO.length"),
            @Mapping(target = "width",source = "pointDO.width"),
            @Mapping(target = "type",source = "shelf.type"),
            @Mapping(target = "direction",source = "shelf.direction"),
            @Mapping(target = "qrCode",source = "shelf.qrCode"),
            @Mapping(target = "shelfCode",source = "shelf.shelfCode"),
            @Mapping(target = "state",source = "shelf.state"),
            @Mapping(target = "taskId",source = "shelf.taskId")
    })
    ShelfDrawDto sheifToShelfDrawDto(Shelf shelf, PointDO pointDO, Coordinate shelfPoint);
}
