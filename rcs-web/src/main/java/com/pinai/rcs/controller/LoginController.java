package com.pinai.rcs.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.converter.UserConverter;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.resp.LoginOutputResp;
import com.pinai.rcs.entity.req.LoginReq;
import com.pinai.rcs.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 登录控制器
 *
 * @author pinai
 * @date 2021/11/29
 */
@RestController
@RequestMapping("/user")
@Api(value = "用户登录", tags = "用户登录")
@Slf4j
public class LoginController {

    @Autowired
    private AuthService authService;

    @ApiOperation(value = "用户登录")
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public RestResponse<String> addUser(@RequestBody @Validated LoginReq loginReq) {
        User user = UserConverter.INSTANCE.loginReqToDto(loginReq);
        log.info("login user info: [{}]", JSONUtil.toJsonStr(user));
        return RestResponse.ok(authService.login(user));
    }

    @ApiOperation(value = "用户退出")
    @GetMapping(value = "/logout")
    public RestResponse<Boolean> logout() {
        return RestResponse.ok(authService.logout());
    }


    @ApiOperation(value = "获取用户信息")
    @GetMapping("info")
    public RestResponse getUserInfo() {
        LoginOutputResp outputResp = UserConverter.INSTANCE.loginOutputToResp(authService.getUserInfo());
        return RestResponse.ok(outputResp);
    }

}
