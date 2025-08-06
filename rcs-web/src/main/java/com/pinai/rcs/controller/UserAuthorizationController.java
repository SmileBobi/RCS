package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.converter.UserAuthorizationConverter;
import com.pinai.rcs.entity.dto.UserAuthorizationDTO;
import com.pinai.rcs.entity.req.UserAuthorizationReq;
import com.pinai.rcs.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 *
 * @author pinai
 * @date 2021/12/01
 */
@RestController
@RequestMapping("/user/authorization")
@Api(value = "用户授权操作", tags = "用户授权操作")
@Slf4j
public class UserAuthorizationController {

    @Autowired
    private AuthService authService;

    @ApiOperation(value = "角色授权")
    @PostMapping(value = "role")
    public RestResponse role(@RequestBody UserAuthorizationReq req) {
        UserAuthorizationDTO dto = UserAuthorizationConverter.INSTANCE.authorizationToDto(req);
        return RestResponse.ok(authService.role(dto));
    }

    @ApiOperation(value = "菜单资源授权")
    @PostMapping(value = "permission")
    public RestResponse permission(@RequestBody UserAuthorizationReq req) {
        UserAuthorizationDTO dto = UserAuthorizationConverter.INSTANCE.authorizationToDto(req);
        return RestResponse.ok(authService.permission(dto));
    }

    @ApiOperation(value = "用户绑定角色Key")
    @GetMapping(value = "/getUserRole/{userId}")
    public RestResponse getUserRole(@PathVariable("userId") String userId) {
        return RestResponse.ok(authService.getUserRoleKeyList(userId));
    }

    @ApiOperation(value = "角色绑定权限码")
    @GetMapping(value = "/getRolePermission/{roleId}")
    public RestResponse getRolePermission(@PathVariable("roleId") String roleId) {
        return RestResponse.ok(authService.getRoleBindPermission(roleId));
    }
}