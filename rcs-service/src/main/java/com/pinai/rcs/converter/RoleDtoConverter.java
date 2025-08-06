package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.dto.RoleDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 角色转换
 *
 * @author pinai
 * @date 2021/12/01
 */
@Mapper(componentModel = "spring")
public interface RoleDtoConverter {

    RoleDtoConverter INSTANCE = Mappers.getMapper(RoleDtoConverter.class);


    /**
     * 角色dto
     *
     * @param role 角色
     * @return {@link RoleDTO}
     */
    List<RoleDTO> roleToDto(List<Role> role);
}
