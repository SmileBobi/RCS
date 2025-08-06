package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.dto.RoleQueryDTO;
import com.pinai.rcs.entity.req.RoleQueryReq;
import com.pinai.rcs.entity.req.RoleReq;
import com.pinai.rcs.entity.req.RoleUpdateReq;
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
public interface RoleConverter {

    RoleConverter INSTANCE = Mappers.getMapper(RoleConverter.class);

    /**
     * 角色要求的作用
     *
     * @param req 要求的事情
     * @return {@link Role}
     */
    Role roleReqToRole(RoleReq req);

    /**
     * 角色更新要求的角色
     *
     * @param req 要求的事情
     * @return {@link Role}
     */
    Role roleUpdateReqToRole(RoleUpdateReq req);

    /**
     * 查询dto
     *
     * @param queryReq 查询请求
     * @return {@link RoleQueryDTO}
     */
    @Mappings({
            @Mapping(target = "pageNo", source = "page.pageNo"),
            @Mapping(target = "pageSize", source = "page.pageSize"),
    })
    RoleQueryDTO queryToDto(RoleQueryReq queryReq);

}
