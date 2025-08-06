package com.pinai.rcs.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class ModifyTaskPriorityDto {

    private List<String> taskIds;

    private Integer priority;

}
