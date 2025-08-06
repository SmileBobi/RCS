package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.LoginOutputDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 角色转换
 *
 * @author pinai
 * @date 2021/12/01
 */
@Mapper(componentModel = "spring")
public interface UserDtoConverter {

    UserDtoConverter INSTANCE = Mappers.getMapper(UserDtoConverter.class);

    /**
     * 用户登录输出dto
     *
     * @param user 用户
     * @return {@link LoginOutputDTO}
     */
    LoginOutputDTO userToLoginOutputDto(User user);
}
