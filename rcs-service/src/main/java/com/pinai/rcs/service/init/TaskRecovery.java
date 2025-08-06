package com.pinai.rcs.service.init;

import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.event.eneity.TaskMatchEntity;
import com.pinai.rcs.service.AlgoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * 系统启动任务恢复
 */
@Component
@Slf4j
public class TaskRecovery {

    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private AlgoService algoService;

    @PostConstruct
    public void onStart() {
        // 车辆分配后，没有执行
        this.assignTaskExecute();
        // 执行任务匹配
        this.taskMatch();
    }

    private void assignTaskExecute() {
        try {
            List<VehicleAlgDto> allVehicle = algoService.getAllVehicle();
            for (VehicleAlgDto vehicleAlgDto : allVehicle) {
                if (StrUtil.isNotBlank(vehicleAlgDto.getTaskId()) && StrUtil.isBlank(vehicleAlgDto.getSubTaskId())) {
                    eventProducer.post(IdentifierConstant.TASK_EXECUTE, vehicleAlgDto.getVehicleId());
                }
            }
        } catch (Exception e) {
            log.error("已分配任务执行，重新启动失败", e);
        }
    }

    private void taskMatch() {
        TaskMatchEntity taskMatchEntity = new TaskMatchEntity();
        eventProducer.post(IdentifierConstant.TASK_MATCH, taskMatchEntity);
    }


}
