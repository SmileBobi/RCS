package com.pinai.rcs.converter;

import cn.hutool.core.lang.tree.Tree;
import com.pinai.rcs.entity.dto.PermissionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;
import org.mybatis.spring.annotation.MapperScans;

import java.util.List;

/**
 * 角色转换
 *
 * @author pinai
 * @date 2021/12/01
 */
@Mapper(componentModel = "spring")
public interface PermissionTreeConverter {

    PermissionTreeConverter INSTANCE = Mappers.getMapper(PermissionTreeConverter.class);


    //@Mappings({
    //        @Mapping(target = "permissionId", expression = "java(tree.getId())"),
    //        @Mapping(target = "parentId", expression = "java(tree.getParentId())"),
    //})
    //PermissionDTO treeToDto(Tree<PermissionDTO> tree);

    //List<PermissionDTO> treeListToDto(List<Tree<String>> treeList);
}
