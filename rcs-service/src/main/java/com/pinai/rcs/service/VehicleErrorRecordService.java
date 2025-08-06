package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.VehicleErrorRecordPageQuery;
import com.pinai.rcs.entity.db.VehicleErrorRecord;
import com.pinai.rcs.entity.dto.VERPageInitialDto;

public interface VehicleErrorRecordService extends IService<VehicleErrorRecord> {

    /**
     * 人工添加异常预警信息
     * @param vehicleErrorRecord
     * @return
     */
    RestResponse saveData(VehicleErrorRecord vehicleErrorRecord);

    /**
     * 分页查询异常预警信息
     * @param vehicleErrorRecordPageQuery
     * @return
     */
    VERPageInitialDto selectInitialData(VehicleErrorRecordPageQuery vehicleErrorRecordPageQuery);

    /**
     * 关闭异常记录
     * @param id 异常记录id
     * @return
     */
    RestResponse closeErrorRecord(Long id);
}
