package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.rcs.entity.db.DistinctTaskStatusNumDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.TaskQueryDto;

import java.util.List;
import java.util.Map;

public interface TaskMapper extends BaseMapper<TaskDO> {

    List<DistinctTaskStatusNumDO> distinctTaskStatusNum(TaskQueryDto taskQuery);

}
