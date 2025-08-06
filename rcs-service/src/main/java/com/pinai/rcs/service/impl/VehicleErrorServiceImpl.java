package com.pinai.rcs.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.VehicleErrorPageQuery;
import com.pinai.rcs.constant.VehicleResponseCode;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleError;
import com.pinai.rcs.entity.dto.VehicleErrorTypeDto;
import com.pinai.rcs.mapper.VehicleErrorMapper;
import com.pinai.rcs.service.VehicleErrorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class VehicleErrorServiceImpl extends ServiceImpl<VehicleErrorMapper, VehicleError> implements VehicleErrorService {
    @Override
    public RestResponse saveData(VehicleError vehicleError) {
        LambdaQueryWrapper<VehicleError> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(VehicleError::getErrorType, vehicleError.getErrorType());
        VehicleError errorType = baseMapper.selectOne(lambdaQueryWrapper);
        if (!ObjectUtil.isEmpty(errorType)) {
            return RestResponse.fail(VehicleResponseCode.VEHICLE_ERROR_TYPE_REPEAT);
        }

        //生成异常编号
        String maxErrorCode = queryMaxerrorCode();
        vehicleError.setErrorCode(errorCodeGenerate(maxErrorCode));

        //添加创建修改用户
        vehicleError.setCreateUser("admin");
        vehicleError.setUpdateUser("admin");

        int insert = baseMapper.insert(vehicleError);
        if (insert <= 0) {
            return RestResponse.fail(VehicleResponseCode.VEHICLE_ERROR_SAVE_FAIL);
        }

        return RestResponse.OK_VOID;
    }

    @Override
    public String queryMaxerrorCode() {
        QueryWrapper<VehicleError> queryWrapper = new QueryWrapper();
        queryWrapper.select("max(error_code) as errorCode");
        VehicleError vehicleError = baseMapper.selectOne(queryWrapper);
        //初始化
        if (ObjectUtil.isEmpty(vehicleError)) {
            return "0";
        }
        return vehicleError.getErrorCode();
    }

    @Override
    public PageResult<VehicleError> selectList(VehicleErrorPageQuery vehicleErrorPageQuery) {
        LambdaQueryWrapper<VehicleError> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StrUtil.isNotBlank(vehicleErrorPageQuery.getErrorCode()), VehicleError::getErrorCode, vehicleErrorPageQuery.getErrorCode());
        wrapper.like(StrUtil.isNotBlank(vehicleErrorPageQuery.getErrorType()), VehicleError::getErrorType, vehicleErrorPageQuery.getErrorType());
        wrapper.eq(vehicleErrorPageQuery.getErrorGrade() != null, VehicleError::getErrorGrade, vehicleErrorPageQuery.getErrorGrade());
        IPage<VehicleError> page = new Page(vehicleErrorPageQuery.getPage().getPageNo(), vehicleErrorPageQuery.getPage().getPageSize());
        IPage<VehicleError> vehicleErrorIPage = baseMapper.selectPage(page, wrapper);
        return new PageResult<>((int) vehicleErrorIPage.getTotal(), vehicleErrorIPage.getRecords());
    }

    @Override
    public RestResponse updateData(VehicleError vehicleError) {
        LambdaQueryWrapper<VehicleError> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(VehicleError::getErrorType, vehicleError.getErrorType());
        VehicleError errorType = baseMapper.selectOne(lambdaQueryWrapper);
        //异常类型已存在
        if (!ObjectUtil.isEmpty(errorType)) {
            //不是本身
            if (!vehicleError.getId().equals(errorType.getId())) {
                return RestResponse.fail(VehicleResponseCode.VEHICLE_ERROR_TYPE_REPEAT);
            }
        }

        //获取修改用户
        vehicleError.setUpdateUser("updateUser");

        int i = baseMapper.updateById(vehicleError);
        if (i <= 0) {
            return RestResponse.fail(VehicleResponseCode.VEHICLE_ERROR_UPDATE_FAIL);
        }
        return RestResponse.OK_VOID;
    }

    @Override
    public List<VehicleErrorTypeDto> getErrorTypeList() {
        QueryWrapper<VehicleError> wrapper = new QueryWrapper<>();
        wrapper.select("id,error_type");
        List<VehicleError> errorTypes = baseMapper.selectList(wrapper);
        if (errorTypes.size() <= 0) {
            return null;
        }

        List<VehicleErrorTypeDto> errorTypeList = new ArrayList<>();
        for (VehicleError v : errorTypes) {
            errorTypeList.add(new VehicleErrorTypeDto(v.getId(),v.getErrorType()));
        }

        return errorTypeList;
    }

    /**
     * 异常编号处理
     *
     * @param errorCode 异常编号
     * @return {@link String}
     */
    private String errorCodeGenerate(String errorCode) {
        int code = Integer.parseInt(errorCode) + 1;
        String prefix = "0000";
        if (String.valueOf(code).length() == 2) {
            prefix = "000";
        }
        if (String.valueOf(code).length() == 3) {
            prefix = "00";
        }
        if (String.valueOf(code).length() == 4) {
            prefix = "0";
        }
        return prefix + code;
    }
}
