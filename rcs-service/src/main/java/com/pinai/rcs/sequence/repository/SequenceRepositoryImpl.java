package com.pinai.rcs.sequence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.entity.db.ShardSequenceDO;
import com.pinai.rcs.mapper.ShardSequenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

@Repository
public class SequenceRepositoryImpl implements SequenceRepository {
    @Resource
    private ShardSequenceMapper shardSequenceMapper;

    @Override
    public Long selectCurrentValue(String name) {
        LambdaQueryWrapper<ShardSequenceDO> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(ShardSequenceDO::getName, name);
        ShardSequenceDO shardSequenceDO = shardSequenceMapper.selectOne(queryWrapper);
        return shardSequenceDO == null ? null : shardSequenceDO.getValue();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public boolean insert(String name) {
        ShardSequenceDO shardSequenceDO = new ShardSequenceDO();
        shardSequenceDO.setName(name);
        shardSequenceDO.setValue(0L);
        shardSequenceDO.setUpdateTime(new Date());
        return shardSequenceMapper.insert(shardSequenceDO) > 0;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public boolean updateCurrentValue(String name, Long oldValue, Long newValue) {
        LambdaUpdateWrapper<ShardSequenceDO> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(ShardSequenceDO::getName, name);
        updateWrapper.eq(ShardSequenceDO::getValue, oldValue);
        updateWrapper.set(ShardSequenceDO::getValue, newValue);
        return shardSequenceMapper.update(null, updateWrapper) > 0;
    }

}
