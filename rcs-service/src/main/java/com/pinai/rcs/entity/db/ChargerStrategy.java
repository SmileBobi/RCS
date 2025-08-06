package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("t_charger_strategy")
@Data
public class ChargerStrategy {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 最大上限阈值
     */
    private int maxEqThreshold;

    /**
     * 最低充电阈值
     */
    private int minEqThreshold;
    /**
     * 最大充电阈值
     */
    private int maxTimeThreshold;

    /**
     * 退出任务时间
     */
    private int exitTaskTime;

}
