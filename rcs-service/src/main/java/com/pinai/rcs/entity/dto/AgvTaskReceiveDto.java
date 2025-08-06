package com.pinai.rcs.entity.dto;

import lombok.Data;

@Data
public class AgvTaskReceiveDto extends BaseTaskReceiveDto {

    /**
     * 货架编码
     */
    private String shelfId;

    /**
     * 运输类型
     */
    private String transferType;

    /**
     * 任务类型
     */
    private String taskType;

}
