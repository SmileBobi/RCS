package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.RolePermission;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.UserAuthorizationDTO;
import com.pinai.rcs.entity.dto.UserQueryDTO;
import com.pinai.rcs.entity.req.*;
import com.pinai.rcs.entity.resp.BaseUserInfoResp;
import com.pinai.rcs.entity.resp.UserInfoResp;
import com.pinai.rcs.entity.resp.UserQueryInfoResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 用户授权转换器
 *
 * @author pinai
 * @date 2021/12/03
 */
@Mapper(componentModel = "spring")
public interface UserAuthorizationConverter {

    UserAuthorizationConverter INSTANCE = Mappers.getMapper(UserAuthorizationConverter.class);

    /**
     * 授权dto
     *
     * @param req 要求的事情
     * @return {@link UserAuthorizationDTO}
     */
    UserAuthorizationDTO authorizationToDto(UserAuthorizationReq req);
}
