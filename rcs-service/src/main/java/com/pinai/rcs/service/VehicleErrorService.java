package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.VehicleErrorPageQuery;
import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.db.VehicleError;
import com.pinai.rcs.entity.dto.VehicleErrorTypeDto;

import java.util.List;

public interface VehicleErrorService extends IService<VehicleError> {

    /**
     * 保存车辆异常数据
     * @param vehicleError 车辆异常
     * @return
     */
    RestResponse saveData(VehicleError vehicleError);

    /**
     * 查询最大异常编号
     * @return
     */
    String queryMaxerrorCode();

    /**
     * 查询小车异常列表
     * @param vehicleErrorPageQuery
     * @return
     */
    PageResult<VehicleError> selectList(VehicleErrorPageQuery vehicleErrorPageQuery);

    /**
     * 修改异常数据
     * @param vehicleError 车辆异常
     * @return
     */
    RestResponse updateData(VehicleError vehicleError);

    /**
     * 获取异常类型列表
     * @return
     */
    List<VehicleErrorTypeDto> getErrorTypeList();
}
