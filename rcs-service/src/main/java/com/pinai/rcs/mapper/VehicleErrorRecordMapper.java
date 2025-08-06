package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pinai.rcs.common.page.VehicleErrorRecordPageQuery;
import com.pinai.rcs.entity.db.VehicleErrorRecord;
import com.pinai.rcs.entity.dto.VehicleErrorRecordQueryDto;

public interface VehicleErrorRecordMapper extends BaseMapper<VehicleErrorRecord> {
    Page<VehicleErrorRecordQueryDto> findAllAndPage(Page<VehicleErrorRecordQueryDto> page, VehicleErrorRecordPageQuery vehicleErrorRecordPageQuery);
}
