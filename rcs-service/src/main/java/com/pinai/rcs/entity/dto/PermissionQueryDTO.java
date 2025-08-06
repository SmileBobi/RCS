package com.pinai.rcs.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户查询dto
 *
 * @author pinai
 * @date 2021/12/02
 */
@Data
public class PermissionQueryDTO {

    private Integer pageNo;

    private Integer pageSize;

    private String path;

    private String name;
}
