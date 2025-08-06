package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.netty.reply.Coordinate;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.checkerframework.checker.units.qual.C;

import java.util.List;

@Data
@ApiModel(description = "路径指令")
public class RouteReq extends AbstractRestRequest {
    private String vehicleId;

    private List<Coordinate> coordinateList;
}
