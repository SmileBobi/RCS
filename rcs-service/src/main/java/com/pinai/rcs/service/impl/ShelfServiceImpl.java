package com.pinai.rcs.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.page.ShelfPageQuery;
import com.pinai.rcs.common.utils.DateUtil;
import com.pinai.rcs.converter.ShelfQueryDtoConverter;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.dto.ShelfDrawDto;
import com.pinai.rcs.entity.dto.ShelfNumDto;
import com.pinai.rcs.entity.dto.ShelfQueryDto;
import com.pinai.rcs.entity.req.ShelfUpdateReq;
import com.pinai.rcs.mapper.ShelfMapper;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.service.PointService;
import com.pinai.rcs.service.ShelfService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class ShelfServiceImpl extends ServiceImpl<ShelfMapper, Shelf> implements ShelfService {

    @Autowired
    private PointService pointService;

    @Override
    public List<ShelfDrawDto> getDrawShelfs(Long mapId) {
        List<ShelfDrawDto> sdds = Collections.synchronizedList(new ArrayList<>());
        QueryWrapper<Shelf> queryWrapper = new QueryWrapper();
        queryWrapper.eq("map_id", mapId);
        queryWrapper.eq("enabled", "00");
        queryWrapper.eq("delete_flag", "01");
        List<Shelf> shelfs = baseMapper.selectList(queryWrapper);
        shelfs.parallelStream().forEach(e -> {
            PointDO point = pointService.getById(e.getPointId());
            Coordinate shelfPoint = new Coordinate(point.getX(), point.getY());
            ShelfDrawDto shelfDrawDto = ShelfQueryDtoConverter.INSTANCE.sheifToShelfDrawDto(e, point, shelfPoint);
            sdds.add(shelfDrawDto);
        });
        return sdds;
    }

    @Override
    public Shelf getShelfByPoints(Long pointId) {
        QueryWrapper<Shelf> queryWrapper = new QueryWrapper();
        queryWrapper.eq("point_id", pointId);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public Shelf getByQrcode(String shelfQrcode) {
        QueryWrapper<Shelf> queryWrapper = new QueryWrapper();
        queryWrapper.eq("qr_code", shelfQrcode);
        Shelf shelf = baseMapper.selectOne(queryWrapper);
        return shelf;
    }

    @Override
    public Page<Shelf> pageQueryList(ShelfPageQuery pageQuery) {
        Page<Shelf> page = new Page<>(pageQuery.getPage().getPageNo(), pageQuery.getPage().getPageSize());
        LambdaQueryWrapper<Shelf> lambda = Wrappers.lambdaQuery();

        //货架编号
        if (StrUtil.isNotBlank(pageQuery.getShelfCode())) {
            lambda.like(Shelf::getShelfCode, pageQuery.getShelfCode());
        }
        //货架类型
        if (StrUtil.isNotBlank(pageQuery.getType())) {
            lambda.eq(Shelf::getType, pageQuery.getType());
        }

        //货架状态
        if (StrUtil.isNotBlank(pageQuery.getState())) {
            lambda.eq(Shelf::getState, pageQuery.getState());
        }

        //启用状态
        if (StrUtil.isNotBlank(pageQuery.getEnabled())) {
            lambda.eq(Shelf::getEnabled, pageQuery.getEnabled());
        }

        //创建时间
        if (pageQuery.getDateStart() != null && pageQuery.getDateEnd() != null) {
            String startDate = DateUtil.format(pageQuery.getDateStart(), "yyyy-MM-dd HH:mm:ss");
            String endDate = DateUtil.format(pageQuery.getDateEnd(), "yyyy-MM-dd HH:mm:ss");
            lambda.between(startDate != null && endDate != null, Shelf::getCreateTime, startDate, endDate);
        }
        //未删除数据
        lambda.eq(Shelf :: getDeleteFlag, "01");
        return baseMapper.selectPage(page, lambda);
    }


    @Override
    public List<ShelfQueryDto> addDetails(List<Shelf> records) {
        PointDO pointDO = null;
        ShelfQueryDto sqd = null;
        List<ShelfQueryDto> sqdList = new ArrayList<>();
        for (Shelf s : records) {
            sqd = ShelfQueryDtoConverter.INSTANCE.shelfToShelfQueryDto(s);

            //真实坐标
            if (s.getPointId() != null) {
                pointDO = pointService.getById(s.getPointId());
                if (pointDO != null) {
                    sqd.setX(pointDO.getHouseX());
                    sqd.setY(pointDO.getHouseY());
                }
            }
            String createTime = DateUtil.format(s.getCreateTime(), "yyyy-MM-dd HH:mm:ss");

            sqd.setCreateTime(createTime);

            sqdList.add(sqd);
        }

        return sqdList;
    }

    @Override
    public Boolean updateShelf(ShelfUpdateReq shelfUpdateReq) {
        Shelf shelf;
        //批量逻辑删除
        if (shelfUpdateReq.getDeleteFlag().size() > 0) {
            for (int i = 0; i < shelfUpdateReq.getDeleteFlag().size(); i++) {
                shelf = new Shelf();
                shelf.setId((Integer) shelfUpdateReq.getDeleteFlag().get(i));
                shelf.setDeleteFlag("00");
                baseMapper.updateById(shelf);
            }
            return true;
        }
        //页面编辑
        if (StrUtil.isNotBlank(shelfUpdateReq.getId().toString())) {
            shelf = new Shelf();
            shelf.setId(shelfUpdateReq.getId());
            //启用状态
            if (StrUtil.isNotBlank(shelfUpdateReq.getEnabled())) {
                shelf.setEnabled(shelfUpdateReq.getEnabled());
            }
            //货架状态
            if (StrUtil.isNotBlank(shelfUpdateReq.getState())) {
                shelf.setState(shelfUpdateReq.getState());
            }
            baseMapper.updateById(shelf);
            return true;
        }
        return true;
    }

    @Override
    public ShelfNumDto selectEnabledNum(Integer type) {
        ShelfNumDto snd = new ShelfNumDto();
        QueryWrapper<Shelf> queryWrapper = new QueryWrapper();
        queryWrapper.eq("delete_flag", "01");

        if (type == 0) {
            //启用货架总数
            queryWrapper.eq("enabled", "00");
        }
        Integer num = baseMapper.selectCount(queryWrapper);
        snd.setTotal(num);
        if (type == 1) {
            //任务货架总数
            QueryWrapper<Shelf> busyWrapper = new QueryWrapper();
            busyWrapper.eq("state", "00");
            Integer busyShelfNum = baseMapper.selectCount(busyWrapper);
            snd.setBusyShelfNum(busyShelfNum);
            //空闲货架总数
            QueryWrapper<Shelf> freeWrapper = new QueryWrapper();
            freeWrapper.eq("state", "01");
            Integer freeShelfNum = baseMapper.selectCount(freeWrapper);
            snd.setFreeShelfNum(freeShelfNum);
        }
        return snd;
    }
}
