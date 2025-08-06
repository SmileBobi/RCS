package com.pinai.rcs.repository.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.constant.ShelfStateEnum;
import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.mapper.ShelfMapper;
import com.pinai.rcs.repository.ShelfRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Repository
public class ShelfRepositoryImpl implements ShelfRepository {

    @Resource
    private ShelfMapper shelfMapper;

    @Override
    public List<Shelf> getShelfListByShelfCodes(List<String> shelfCodeList) {
        if (CollectionUtil.isEmpty(shelfCodeList)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<Shelf> wrapper = Wrappers.lambdaQuery();
        wrapper.in(Shelf::getShelfCode, shelfCodeList);
        return shelfMapper.selectList(wrapper);
    }

    @Override
    public Shelf getShelfByShelfCode(String shelfCode) {
        LambdaQueryWrapper<Shelf> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Shelf::getShelfCode, shelfCode);
        return shelfMapper.selectOne(wrapper);
    }

    /**
     * 修改货架状态为任务执行中
     * @param taskId
     * @param shelfId
     * @return
     */
    @Override
    public int assignTaskToShelf(String taskId, String shelfId) {
        LambdaUpdateWrapper<Shelf> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(Shelf::getShelfCode, shelfId);
        wrapper.set(Shelf::getState, ShelfStateEnum.EXECUTING.getState());
        wrapper.set(Shelf::getTaskId, taskId);
        return shelfMapper.update(null, wrapper);
    }

    @Override
    public int updateTaskComplete(String shelfCode) {
        LambdaUpdateWrapper<Shelf> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(Shelf::getShelfCode, shelfCode);
        updateWrapper.set(Shelf::getTaskId, null);
        return shelfMapper.update(null, updateWrapper);
    }

    @Override
    public List<Shelf> getAllShelfs() {
        LambdaQueryWrapper<Shelf> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Shelf::getEnabled, "00");
        wrapper.eq(Shelf::getDeleteFlag,"01");
        return shelfMapper.selectList(wrapper);
    }
}
