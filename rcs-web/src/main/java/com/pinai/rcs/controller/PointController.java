package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.utils.EasyExcelUtil;
import com.pinai.rcs.common.utils.FileUtil;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.model.TestModel;
import com.pinai.rcs.entity.req.GetCheckCellReq;
import com.pinai.rcs.entity.req.GetPointByCellReq;
import com.pinai.rcs.entity.req.PointUpdateByCellReq;
import com.pinai.rcs.service.PointService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/point")
@Api(value = "坐标点", tags = "坐标点")
@Slf4j
public class PointController {

    @Autowired
    private PointService pointService;

    @ApiOperation(value = "查询地图坐标点")
    @GetMapping("/list/{id}")
    public RestResponse getPoints(@PathVariable(value="id") Long id){
        //运行中的地图（状态为启用）
        List<PointDO>  points = pointService.getList(id);
        return RestResponse.ok(points);
    }

    @ApiOperation(value = "选中单元格修改坐标点")
    @PostMapping("/update")
    @ResponseBody
    public RestResponse updatePoints(@RequestBody @Validated PointUpdateByCellReq pubcr){
        List<PointDO> points = pointService.getPoints(pubcr);
        boolean result = pointService.updateBatchById(points);
        return RestResponse.ok(result);
    }

    @ApiOperation(value = "选中单元格查询单元格信息")
    @PostMapping("/getPointData")
    @ResponseBody
    public RestResponse getPointData(@RequestBody @Validated GetPointByCellReq gpbcr){
        PointDO points = pointService.getPointDO(gpbcr.getMapId(),gpbcr.getPoint().getPointX(),gpbcr.getPoint().getPointY());
        return RestResponse.ok(points);
    }

    @ApiOperation(value = "绘制选中框用")
    @PostMapping("/getCheckCell")
    @ResponseBody
    public RestResponse getCheckCell(@RequestBody @Validated GetCheckCellReq getCheckCellReq){
        return pointService.getCheckCell(getCheckCellReq);
    }


    //下载模板文件
    @ApiOperation(value = "excel模板文件下载")
    @GetMapping("/download/{fileName}")
    public void getFileOutputStream(HttpServletResponse response, @PathVariable(value="fileName")String fileName){
        FileUtil.downloadLocal(response,fileName);
    }


    //导入excel
    @ApiOperation(value = "excel文件上传")
    @RequestMapping(value = "excelImport", method = {RequestMethod.POST })
    @ResponseBody
    public void excelImport(@RequestPart("file") MultipartFile[] file) throws Exception {
        if(file != null && file.length > 0){
            MultipartFile file1 = file[0];
            Map<String,Object> result = EasyExcelUtil.readExcel(file1,new TestModel(),1);
            Boolean flag = (Boolean) result.get("flag");
            if(flag){
                List<Object> list = (List<Object>) result.get("datas");
                if(list != null && list.size() > 0){
                    for(Object o : list){
                        TestModel xfxx = (TestModel) o;
                        System.out.println(xfxx.getXm()+"/"+xfxx.getWxh()+"/"+xfxx.getSjh());
                    }
                }
            }else{
                System.out.println("表头格式错误");
            }
        }
    }
}
