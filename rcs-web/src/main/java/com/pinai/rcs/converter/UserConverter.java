package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.LoginOutputDTO;
import com.pinai.rcs.entity.dto.UserQueryDTO;
import com.pinai.rcs.entity.req.*;
import com.pinai.rcs.entity.resp.BaseUserInfoResp;
import com.pinai.rcs.entity.resp.LoginOutputResp;
import com.pinai.rcs.entity.resp.UserInfoResp;
import com.pinai.rcs.entity.resp.UserQueryInfoResp;
import org.checkerframework.checker.units.qual.A;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserConverter {

    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

    User userReqToDto(UserAddReq userAddReq);

    User userUadateReqToDto(UserUpdateReq userReq);

    User userUadateStatusReqToDto(UserUpdateStatusReq userReq);

    BaseUserInfoResp insertUserToBaseUserInfoResp(User user);

    /**
     * 用户点播dto
     *
     * @param loginReq 登录请求
     * @return {@link User}
     */
    @Mappings({@Mapping(target = "userName", source = "username")})
    User loginReqToDto(LoginReq loginReq);

    /**
     * 登录输出分别地
     *
     * @param dto dto
     * @return {@link LoginOutputResp}
     */
    LoginOutputResp loginOutputToResp(LoginOutputDTO dto);

    /**
     * 用户查询dto
     *
     * @param req 要求的事情
     * @return {@link UserQueryDTO}
     */
    @Mappings({
            @Mapping(target = "pageNo", source = "page.pageNo"),
            @Mapping(target = "pageSize", source = "page.pageSize")
    })
    UserQueryDTO userQueryToDto(UserQueryReq req);

    /**
     * 用户列表列出要求
     *
     * @param data 数据
     * @return {@link List<UserInfoResp>}
     */
    List<UserQueryInfoResp> UserListToListReq(List<User> data);

}
