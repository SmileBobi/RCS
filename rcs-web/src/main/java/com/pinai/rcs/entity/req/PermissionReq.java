package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.utils.ParamUtil;
import com.pinai.rcs.constant.PermissionEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.checkerframework.checker.units.qual.A;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 角色要求
 *
 * @author pinai
 * @date 2021/12/01
 */
@Data
@ApiModel(description = "权限资源")
public class PermissionReq extends AbstractRestRequest {

    @ApiModelProperty(value = "父级资源编号", required = true)
    @NotNull
    @NotBlank(message = "父级资源编号为空")
    @Length(max = 10)
    private String parentId;

    @ApiModelProperty(value = "资源名称", required = true)
    @NotNull
    @NotBlank(message = "资源名称不能为空")
    @Length(min = 2, max = 10, message = "资源名称必须在2-10位之间")
    private String title;

    @ApiModelProperty(value = "路由名称或按钮名称", required = true)
    @NotNull
    @NotBlank(message = "路由名称或按钮名称不能为空")
    @Length(min = 2, max = 20, message = "路由名称或按钮名称必须在2-20位之间")
    private String name;

    @ApiModelProperty(value = "权限请求路径", required = true)
    private String path;

    @ApiModelProperty(value = "类型", required = true)
    @NotNull(message = "类型不能为空")
    @NotBlank(message = "类型不能为空")
    @Length(max = 1)
    private String type;

    @ApiModelProperty(value = "图标", required = true)
    private String icon;

    @ApiModelProperty(value = "权限启用状态：0：启用 1：禁用", required = true)
    @NotBlank(message = "状态不能为空")
    @NotNull(message = "状态不能为空")
    @Length(max = 1)
    private String status;

    @ApiModelProperty(value = "排序", required = true)
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Override
    public void checkInput() {
        super.checkInput();
        PermissionEnum enumByType = PermissionEnum.getEnumByType(this.type);
        ParamUtil.notNull(enumByType, "非法的权限类型");
        switch (enumByType) {
            case MENU:
            case BUTTON:
                ParamUtil.notBlank(this.path, "权限路径不能为空");
                break;
        }
    }
}
