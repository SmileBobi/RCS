package com.pinai.rcs.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.converter.UserConverter;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.UserQueryDTO;
import com.pinai.rcs.entity.req.*;
import com.pinai.rcs.entity.resp.BaseUserInfoResp;
import com.pinai.rcs.entity.resp.UserQueryInfoResp;
import com.pinai.rcs.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 *
 * @author pinai
 * @date 2021/12/01
 */
@RestController
@RequestMapping("/user")
@Api(value = "用户操作", tags = "用户操作")
@Slf4j
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @ApiOperation(value = "增加用户")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public RestResponse<BaseUserInfoResp> addUser(@RequestBody @Validated UserAddReq userAddReq) {
        User user = UserConverter.INSTANCE.userReqToDto(userAddReq);
        BaseUserInfoResp info = UserConverter.INSTANCE.insertUserToBaseUserInfoResp(userService.createUser(user));
        log.info("user add info : [{}]", JSONUtil.toJsonStr(info));
        return RestResponse.ok(info);
    }

    @ApiOperation(value = "修改用户")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public RestResponse<BaseUserInfoResp> updateUser(@RequestBody @Validated UserUpdateReq updateReq) {
        User user = UserConverter.INSTANCE.userUadateReqToDto(updateReq);
        user.setUserId(StpUtil.getLoginIdAsString());
        BaseUserInfoResp info = UserConverter.INSTANCE.insertUserToBaseUserInfoResp(userService.updateUser(user));
        log.info("user update info : [{}]", JSONUtil.toJsonStr(info));
        return RestResponse.ok(info);
    }

    @ApiOperation(value = "删除用户")
    @DeleteMapping(value = "/delete/{id}")
    public RestResponse<Boolean> delUser(@PathVariable("id") String id) {
        return RestResponse.ok(userService.delUser(id));
    }

    @ApiOperation(value = "用户查询")
    @PostMapping(value = "userQuery")
    public RestResponse<PageResult<UserQueryInfoResp>> userQuery(@RequestBody UserQueryReq req) {
        UserQueryDTO queryDTO = UserConverter.INSTANCE.userQueryToDto(req);
        PageResult<User> result = userService.pageQuery(queryDTO);
        List<UserQueryInfoResp> list = UserConverter.INSTANCE.UserListToListReq(result.getData());
        return RestResponse.ok(new PageResult<>(result.getTotal(), list));
    }

}
