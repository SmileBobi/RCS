package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.dto.PermissionQueryDTO;
import com.pinai.rcs.entity.req.PermissionQueryReq;
import com.pinai.rcs.entity.req.PermissionReq;
import com.pinai.rcs.entity.req.PermissionUpdateReq;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 角色转换
 *
 * @author pinai
 * @date 2021/12/01
 */
@Mapper(componentModel = "spring")
public interface PermissionConverter {

    PermissionConverter INSTANCE = Mappers.getMapper(PermissionConverter.class);


    /**
     * 申请到批准
     *
     * @param req 要求的事情
     * @return {@link PermissionDO}
     */
    PermissionDO reqToPermission(PermissionReq req);

    /**
     * 更新请求许可
     *
     * @param req 要求的事情
     * @return {@link PermissionDO}
     */
    PermissionDO updateReqToPermission(PermissionUpdateReq req);

    @Mappings({
            @Mapping(target = "pageNo", source = "page.pageNo"),
            @Mapping(target = "pageSize", source = "page.pageSize"),
    })
    PermissionQueryDTO queryToDto(PermissionQueryReq queryReq);

}
