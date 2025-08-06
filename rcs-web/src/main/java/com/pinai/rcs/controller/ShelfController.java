package com.pinai.rcs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.ShelfPageQuery;
import com.pinai.rcs.converter.ShelfConverter;
import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.db.Warehouse;
import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.entity.dto.ShelfDrawDto;
import com.pinai.rcs.entity.dto.ShelfNumDto;
import com.pinai.rcs.entity.dto.ShelfQueryDto;
import com.pinai.rcs.entity.req.ShelfAddReq;
import com.pinai.rcs.entity.req.ShelfUpdateReq;
import com.pinai.rcs.service.ShelfService;
import com.pinai.rcs.service.WarehouseMapService;
import com.pinai.rcs.service.WarehouseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/shelf")
@Api(value = "货架管理", tags = "货架管理")
@Slf4j
public class ShelfController {

    @Autowired
    private ShelfService shelfService;
    @Autowired
    private WarehouseMapService warehouseMapService;

    @ApiOperation(value = "增加货架信息")
    @PostMapping("/add")
    @ResponseBody
    public RestResponse addShelf(@RequestBody @Validated ShelfAddReq shelfAddReq){
        Shelf shelf = ShelfConverter.INSTANCE.ShelfAddReq(shelfAddReq);
        shelf.setCreateTime(new Date());
        WarehouseMap warehouseMap = warehouseMapService.getOne(new LambdaQueryWrapper<WarehouseMap>().eq(WarehouseMap::getStatus,"00"));
        if(warehouseMap!=null){
            shelf.setMapId(warehouseMap.getId());
            shelf.setWarehouseId(warehouseMap.getWarehouseId());
        }
        shelfService.save(shelf);
        return RestResponse.OK_VOID;
    }

    @ApiOperation(value = "查询货架信息")
    @PostMapping("/selectList")
    @ResponseBody
    public RestResponse selectList(@RequestBody @Validated ShelfPageQuery shelfPageQuery){
        //获取货架数据
        Page<Shelf> shelfPage = shelfService.pageQueryList(shelfPageQuery);
        List<ShelfQueryDto> shelfDetails = null;
        //补充信息
        if(shelfPage.getRecords().size()>0){
            shelfDetails =shelfService.addDetails(shelfPage.getRecords());
        }
        PageResult<ShelfQueryDto> result = new PageResult<>((int) shelfPage.getTotal(), shelfDetails);
        return RestResponse.ok(result);
    }

    @ApiOperation(value = "编辑货架信息")
    @PostMapping("/update")
    @ResponseBody
    public RestResponse updateShelf(@RequestBody @Validated ShelfUpdateReq shelfUpdateReq){
        shelfService.updateShelf(shelfUpdateReq);
        return RestResponse.OK_VOID;
    }

    @ApiOperation(value = "查询启用的货架总数")
    @GetMapping("/selectEnabledNum/{type}")
    @ResponseBody
    public RestResponse selectEnabledNum(@PathVariable(value="type")Integer type){
        //获取启用的货架总数
        ShelfNumDto result = shelfService.selectEnabledNum(type);
        return RestResponse.ok(result);
    }

    @ApiOperation(value = "查询要绘制的货架信息")
    @GetMapping("/getDrawShelfs/{mapId}")
    @ResponseBody
    public RestResponse getDrawShelfs(@PathVariable(value="mapId") Long mapId){
        //获取启用的货架数量
        List<ShelfDrawDto> drawShelfs = shelfService.getDrawShelfs(mapId);
        return RestResponse.ok(drawShelfs);
    }
}
