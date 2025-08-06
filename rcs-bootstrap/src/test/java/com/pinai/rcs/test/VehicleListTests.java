package com.pinai.rcs.test;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.RcsBootstrap;
import com.pinai.rcs.constant.VehicleMessagePath;
import com.pinai.rcs.constant.VehicleOperationCode;
import com.pinai.rcs.constant.VehicleOperationEnum;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.db.VehicleManufactor;
import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.entity.dto.VehicleModelDto;
import com.pinai.rcs.mapper.VehicleManufactorMapper;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.repository.PointRepository;
import com.pinai.rcs.repository.WarehouseMapRepository;
import com.pinai.rcs.service.*;
import com.pinai.rcs.websocket.WebSocket;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

@SpringBootTest(classes = RcsBootstrap.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class VehicleListTests {
    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private VehicleModelService modelMapper;

    @Autowired
    private ShelfService shelfService;

    @Autowired
    private PointService pointService;

    @Autowired
    private PointRepository pointRepository;

    @Autowired
    private WarehouseMapRepository warehouseMapRepository;

    @Test
    void list() {
        WarehouseMap curUsedMap = warehouseMapRepository.getCurUsedMap();
        List<PointDO> points = pointRepository.getPoints(curUsedMap.getId());

        StringBuilder result = new StringBuilder();

        for (PointDO point : points) {
            result.append("[").append(point.getQrCode()).append(":").append(point.getHouseY()).append(",").append(point.getHouseY()).append("]").append(";");
        }
        System.out.println(result.toString());
    }
}
