package com.pinai.rcs.controller;

import cn.hutool.core.lang.tree.Tree;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.converter.PermissionConverter;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.dto.PermissionNodeDTO;
import com.pinai.rcs.entity.dto.PermissionQueryDTO;
import com.pinai.rcs.entity.req.PermissionQueryReq;
import com.pinai.rcs.entity.req.PermissionReq;
import com.pinai.rcs.entity.req.PermissionUpdateReq;
import com.pinai.rcs.service.PermissionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 权限控制器
 *
 * @author pinai
 * @date 2021/12/01
 */
@RestController
@RequestMapping("/permission")
@Api(value = "权限资源操作", tags = "权限资源操作")
@Slf4j
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @ApiOperation(value = "添加")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public RestResponse<Boolean> addUser(@RequestBody @Validated PermissionReq req) {
        PermissionDO permissionDO = PermissionConverter.INSTANCE.reqToPermission(req);
        return RestResponse.ok(permissionService.addPermission(permissionDO));
    }

    @ApiOperation(value = "更新")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public RestResponse<Boolean> update(@RequestBody @Validated PermissionUpdateReq req) {
        PermissionDO permissionDO = PermissionConverter.INSTANCE.updateReqToPermission(req);
        return RestResponse.ok(permissionService.updatePermission(permissionDO));
    }

    @ApiOperation(value = "删除")
    @RequestMapping(value = "/del/{permissionId}", method = RequestMethod.DELETE)
    public RestResponse<Boolean> del(@PathVariable("permissionId") String permissionId) {
        return RestResponse.ok(permissionService.deletePermission(permissionId));
    }

    @ApiOperation(value = "权限查询查询")
    @PostMapping(value = "query")
    public RestResponse<PageResult<PermissionDO>> query(@RequestBody PermissionQueryReq req) {
        PermissionQueryDTO dto = PermissionConverter.INSTANCE.queryToDto(req);
        return RestResponse.ok(permissionService.pageQuery(dto));
    }

    @ApiOperation(value = "获取菜单列表")
    @GetMapping(value = "/tree")
    public RestResponse<List<PermissionNodeDTO>> tree() {
        List<PermissionNodeDTO> tree = permissionService.getTree();
        return RestResponse.ok(tree);
    }
}
