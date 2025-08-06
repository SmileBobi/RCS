package com.pinai.rcs.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 用户授权dto
 *
 * @author pinai
 * @date 2021/12/03
 */
@Data
public class UserAuthorizationDTO {

    /**
     * 角色ID或权限ID
     */
    private String resourceId;

    private List<String> ids;

}
