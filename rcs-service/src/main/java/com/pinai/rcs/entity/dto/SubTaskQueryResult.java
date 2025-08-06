package com.pinai.rcs.entity.dto;

import com.pinai.rcs.entity.db.SubTaskDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class SubTaskQueryResult extends SubTaskDO {

    private String subTaskTypeDesc;

    private String subTaskStatusDesc;

}
