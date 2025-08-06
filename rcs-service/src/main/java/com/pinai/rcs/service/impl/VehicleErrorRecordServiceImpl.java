package com.pinai.rcs.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.VehicleErrorRecordPageQuery;
import com.pinai.rcs.constant.VehicleErrorState;
import com.pinai.rcs.constant.VehicleResponseCode;
import com.pinai.rcs.entity.db.VehicleErrorRecord;
import com.pinai.rcs.entity.dto.VERPageInitialDto;
import com.pinai.rcs.entity.dto.VehicleErrorRecordQueryDto;
import com.pinai.rcs.entity.dto.VehicleErrorTypeDto;
import com.pinai.rcs.mapper.VehicleErrorRecordMapper;
import com.pinai.rcs.service.VehicleErrorRecordService;
import com.pinai.rcs.service.VehicleErrorService;
import com.pinai.rcs.service.VehicleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class VehicleErrorRecordServiceImpl extends ServiceImpl<VehicleErrorRecordMapper, VehicleErrorRecord> implements VehicleErrorRecordService {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private VehicleErrorService vehicleErrorService;

    @Override
    public RestResponse saveData(VehicleErrorRecord vehicleErrorRecord) {
        //添加异常状态
        vehicleErrorRecord.setState(VehicleErrorState.UNRESOLVED);
        //添加创建用户
        vehicleErrorRecord.setCreateUser("admin");
        int insert = baseMapper.insert(vehicleErrorRecord);
        if (insert <= 0) {
            return RestResponse.fail(VehicleResponseCode.VEHICLE_ERROR_SAVE_FAIL);
        }

        return RestResponse.OK_VOID;
    }

    @Override
    public VERPageInitialDto selectInitialData(VehicleErrorRecordPageQuery vehicleErrorRecordPageQuery) {
        //小车标号列表数据
        List<String> vehicleIdList = vehicleService.getVehicleIdList();

        //小车异常类型列表
        List<VehicleErrorTypeDto> errorTypeList = vehicleErrorService.getErrorTypeList();

        //分页预警列表数据
        Page<VehicleErrorRecordQueryDto> pageVerqd = new Page<>(vehicleErrorRecordPageQuery.getPage().getPageNo(), vehicleErrorRecordPageQuery.getPage().getPageSize());
        Page<VehicleErrorRecordQueryDto> page = baseMapper.findAllAndPage(pageVerqd, vehicleErrorRecordPageQuery);
        PageResult<VehicleErrorRecordQueryDto> pageResult = new PageResult<>((int) page.getTotal(), page.getRecords());
        return new VERPageInitialDto(vehicleIdList,errorTypeList,pageResult);
    }

    @Override
    public RestResponse closeErrorRecord(Long id) {
        VehicleErrorRecord vehicleErrorRecord = new VehicleErrorRecord();
        vehicleErrorRecord.setId(id);
        vehicleErrorRecord.setState(VehicleErrorState.RESOLVED);
        //获取处理用户
        vehicleErrorRecord.setHandleUser("handleUser");

        int i = baseMapper.updateById(vehicleErrorRecord);
        if(i <= 0){
            return RestResponse.fail(VehicleResponseCode.VEHICLE_ERROR_CLOSE_FAIL);
        }

        return RestResponse.OK_VOID;
    }
}
