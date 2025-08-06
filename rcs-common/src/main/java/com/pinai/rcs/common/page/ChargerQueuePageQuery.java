package com.pinai.rcs.common.page;

import com.pinai.rcs.common.api.req.AbstractPageQueryRestRequest;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(value = "充电桩任务查询入参")
public class ChargerQueuePageQuery extends AbstractPageQueryRestRequest {

}
