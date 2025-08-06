package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.entity.db.ShelfType;
import com.pinai.rcs.service.ShelfTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/shelfType")
@Api(value = "货架类型", tags = "货架类型")
@Slf4j
public class ShelfTypeController {

    @Autowired
    private ShelfTypeService shelfTypeService;

    @ApiOperation(value = "查询货架类型")
    @GetMapping("list")
    public RestResponse list(){
        List<ShelfType> list = shelfTypeService.list();
        return RestResponse.ok(list);
    }
}
