package com.pinai.rcs.entity.dto;

import com.pinai.rcs.netty.reply.Coordinate;
import lombok.Data;

import java.util.List;

@Data
public class PathDto {
    /**
     *小车ID
     */
    private String id;

    /**
     *子任务ID
     */
    private String subTaskId;

    /**
     * 子任务路径集合
     */
    private List<Coordinate> coordinateList;
}
