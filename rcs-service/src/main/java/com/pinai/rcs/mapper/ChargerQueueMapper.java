package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.rcs.entity.db.ChargerQueue;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ChargerQueueMapper  extends BaseMapper<ChargerQueue> {
    /**
     * 排序后的任务队列：充电中>待充电优先级高>待充电优先级低
     * @param pageNo
     * @param pageSize
     * @return
     */
    List<ChargerQueue> getPageTaskQueue(@Param("pageNo")int pageNo,@Param("pageSize") int pageSize);
}
