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
public class RoleQueryDTO {

    private Integer pageNo;

    private Integer pageSize;

    private String status;

    private String roleName;
}
