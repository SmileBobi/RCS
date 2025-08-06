package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.utils.ParamUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javafx.scene.Parent;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 基本用户点播
 *
 * @author pinai
 * @date 2021/12/02
 */
@Data
@ApiModel("基本用户入参")
public class BaseUserReq extends AbstractRestRequest {

    @ApiModelProperty(value = "姓名", required = true)
    @NotNull
    @NotBlank
    @Length(min = 2, max = 6, message = "姓名长度必须在{min}和{max}之间")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5]{0,}$", message = "名称只能输入是中文字符")
    private String nickName;

    @ApiModelProperty(value = "用户名", required = true)
    @NotNull
    @NotBlank
    @Length(min = 2, max = 12, message = "用户名长度必须在{min}和{max}之间")
    @Pattern(regexp = "^[A-Za-z]+$", message = "名称只能输入是中文字符")
    private String userName;

    @ApiModelProperty(value = "状态", required = true)
    @NotNull
    @NotBlank
    private String status;

    @ApiModelProperty(value = "手机号码", required = false)
    private String mobile;

    @ApiModelProperty(value = "职位", required = false)
    private String position;

    @Override
    public void checkInput() {
        super.checkInput();
        ParamUtil.notNullCheckLength(2, 6, this.getPosition(), "职位长度必须在2和6之间");
        String pattern = "^(13[0-9]|14[5|7]|15[0|1|2|3|4|5|6|7|8|9]|18[0|1|2|3|4|5|6|7|8|9])\\d{8}$";
        ParamUtil.notNullCheckRegex(pattern, this.getMobile(), "手机号码不合法");
    }
}
