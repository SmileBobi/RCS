package com.pinai.rcs.entity.dto;

import lombok.Data;
import java.util.List;

@Data
public class AmrTaskReceiveDto {

    private List<AmrSubTaskReceiveDto> subTaskList;

    /**
     * 地图 ID
     */
    private Long mapId;

    /**
     * 目的地
     */
    private String destinationPointName;

    /**
     * 优先级
     */
    private int priority;

    /**
     * 任务类型
     */
    private String taskType;

}
