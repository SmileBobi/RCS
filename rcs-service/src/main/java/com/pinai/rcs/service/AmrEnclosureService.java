package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.entity.db.AmrEnclosure;
import com.pinai.rcs.entity.resp.AMREnclosureQueryResp;

public interface AmrEnclosureService extends IService<AmrEnclosure> {
    AMREnclosureQueryResp getData(Long mapId);

    RestResponse addEnclosure(AmrEnclosure enclosure);
}
