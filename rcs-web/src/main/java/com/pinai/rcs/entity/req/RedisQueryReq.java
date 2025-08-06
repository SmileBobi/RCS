package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import lombok.Data;

@Data
public class RedisQueryReq extends AbstractRestRequest {

    private String redisKey;

}
