package com.pinai.rcs.entity.db;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pinai.rcs.netty.reply.Coordinate;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@TableName("t_subtask")
public class SubTaskDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String subtaskId;

    private String taskId;

    private String taskType;
    /**
     * 起点
     */
    private Long origin;
    /**
     * 终点
     */
    private Long destination;

    private String destinationPointName;

    private String vehicleId;

    private String status;

    private String shelfId;

    private Date startTime;

    private Date finishTime;

    private Date createTime;

    /**
     * 保存内容为json串，对应对象为 SubtaskGoodsInfo
     */
    private String goodsInfo;

    private Integer seq;

    /**
     * 保存为json串，对应对象为List<Coordinate>
     */
    private String path;

    /**
     * 重新路径规划过的点坐标集合，保存为json串，对应对象为List<Coordinate>
     */
    private String reroutePointList;

    public void addReroutePoint(Coordinate point) {
        List<Coordinate> pointList = null;
        if (StrUtil.isBlank(this.reroutePointList)) {
            pointList = new ArrayList<>();
        } else {
            pointList = JSONUtil.toList(this.reroutePointList, Coordinate.class);
        }
        if (!pointList.contains(point)) {
            pointList.add(point);
            this.reroutePointList = JSONUtil.toJsonStr(pointList);
        }
    }

}
