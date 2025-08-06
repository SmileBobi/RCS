package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.entity.resp.SystemInfoResp;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/system")
@Api(tags = "系统信息")
public class SystemController {

    @Value("${rcs.project.version}")
    private String projectVersion;

    @PostMapping(value = "/info")
    public RestResponse<SystemInfoResp> systemInfo() {
        SystemInfoResp systemInfoResp = new SystemInfoResp();
        systemInfoResp.setProjectVersion(projectVersion);
        return RestResponse.ok(systemInfoResp);
    }

}
