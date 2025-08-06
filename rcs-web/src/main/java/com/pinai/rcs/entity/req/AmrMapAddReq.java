package com.pinai.rcs.entity.req;

import com.pinai.rcs.entity.dto.AmrContrastPointInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(description = "amr新建地图")
public class AmrMapAddReq {

    @ApiModelProperty(value = "地图名称", required = true)
    @NotNull
    @NotBlank
    private String name;

    @ApiModelProperty(value = "显示高度（px）", required = true)
    @NotNull
    private Integer length;

    @ApiModelProperty(value = "显示宽度(PX)", required = true)
    @NotNull
    private Integer width;

    @ApiModelProperty(value = "实际高度(mm)", required = true)
    @NotNull
    private Integer houseLength;

    @ApiModelProperty(value = "实际宽度(mm)", required = true)
    @NotNull
    private Integer houseWidth;

    @ApiModelProperty(value = "slam地图实际x坐标(mm)", required = true)
    @NotNull
    private Integer slamX;

    @ApiModelProperty(value = "slam地图实际y坐标(mm)", required = true)
    @NotNull
    private Integer slamY;

    @ApiModelProperty(value = "cad图实际x坐标(mm)", required = true)
    @NotNull
    private Integer actualX;

    @ApiModelProperty(value = "cad图实际y坐标(mm)", required = true)
    @NotNull
    private Integer actualY;
}
