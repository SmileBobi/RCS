package com.pinai.rcs.controller;

import cn.hutool.json.JSONUtil;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.converter.RoleConverter;
import com.pinai.rcs.entity.db.Role;
import com.pinai.rcs.entity.dto.RoleQueryDTO;
import com.pinai.rcs.entity.req.RoleQueryReq;
import com.pinai.rcs.entity.req.RoleReq;
import com.pinai.rcs.entity.req.RoleUpdateReq;
import com.pinai.rcs.service.RoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器
 *
 * @author pinai
 * @date 2021/12/01
 */
@RestController
@RequestMapping("/role")
@Api(value = "角色操作", tags = "角色操作")
@Slf4j
public class RoleController {

    @Autowired
    private RoleService roleService;

    @ApiOperation(value = "创建角色")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public RestResponse<Role> add(@RequestBody @Validated RoleReq req) {
        Role role = RoleConverter.INSTANCE.roleReqToRole(req);
        log.info("role info : [{}]", JSONUtil.toJsonStr(role));
        return RestResponse.ok(roleService.createRole(role));
    }

    @ApiOperation(value = "修改")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public RestResponse<Boolean> update(@RequestBody @Validated RoleUpdateReq req) {
        Role role = RoleConverter.INSTANCE.roleUpdateReqToRole(req);
        log.info("role update : [{}]", JSONUtil.toJsonStr(role));
        return RestResponse.ok(roleService.updateRole(role));
    }

    @ApiOperation(value = "删除")
    @RequestMapping(value = "/del/{roleId}", method = RequestMethod.DELETE)
    public RestResponse<Boolean> del(@PathVariable("roleId") String roleId) {
        return RestResponse.ok(roleService.delRole(roleId));
    }

    @ApiOperation(value = "角色查询")
    @PostMapping(value = "query")
    public RestResponse query(@RequestBody RoleQueryReq req) {
        RoleQueryDTO dto = RoleConverter.INSTANCE.queryToDto(req);
        PageResult<Role> result = roleService.pageQuery(dto);
        return RestResponse.ok(new PageResult<>(result.getTotal(), result.getData()));
    }

    @ApiOperation(value = "roleList")
    @GetMapping(value = "roleList")
    public RestResponse<List<Role>> roleList() {
        return RestResponse.ok(roleService.roleList());
    }
}
