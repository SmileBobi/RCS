package com.pinai.rcs.controller;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.ChargerQueuePageQuery;
import com.pinai.rcs.constant.ChargingQueueEnum;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.entity.db.Charger;
import com.pinai.rcs.entity.db.ChargerQueue;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.StopChargeTaskReceiveDto;
import com.pinai.rcs.entity.resp.ChargerQueueResp;
import com.pinai.rcs.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/chargerQueue")
@Api(value = "充电桩任务", tags = "充电桩任务")
@Slf4j
public class ChargerQueueController {
    @Autowired
    private ChargerQueueService queueService;

    @ApiOperation(value = "充电任务列表")
    @PostMapping("/list")
    public RestResponse list(@RequestBody ChargerQueuePageQuery pageQuery) {
        List<ChargerQueue> chargerQueueList = queueService.list();
        List<ChargerQueue> tallPriorityList = chargerQueueList.stream().filter(queue -> queue.getPriority().equals(ChargingQueueEnum.CHARGING_HIGH_PRIORITY.getType())).collect(Collectors.toList());
        List<ChargerQueue> lowPriorityList = chargerQueueList.stream().filter(queue -> !queue.getPriority().equals(ChargingQueueEnum.CHARGING_HIGH_PRIORITY.getType())).collect(Collectors.toList());
        Page<ChargerQueue> pageTaskQueue = queueService.getPageTaskQueue(pageQuery.getPage().getPageNo(), pageQuery.getPage().getPageSize());
        ChargerQueueResp resp = ChargerQueueResp.builder()
                .list(pageTaskQueue.getRecords())
                .sum(pageTaskQueue.getTotal())
                .lowPriority(lowPriorityList.size())
                .tallPriority(tallPriorityList.size())
                .build();
        return RestResponse.ok(resp);
    }

    @ApiOperation(value = "置顶充电任务")
    @PutMapping("/top/{id}")
    public RestResponse topChargingTask(@PathVariable Long id) {
        return queueService.topChargeTask(id) ? RestResponse.OK_VOID : RestResponse.FAIL_SERVER_ERROR;
    }

    @ApiOperation(value = "退出充电任务")
    @DeleteMapping("/exit/{id}")
    public RestResponse exitTask(@PathVariable String id) {
        return queueService.exitChargingTask(id) ? RestResponse.OK_VOID : RestResponse.FAIL_SERVER_ERROR;
    }
}
