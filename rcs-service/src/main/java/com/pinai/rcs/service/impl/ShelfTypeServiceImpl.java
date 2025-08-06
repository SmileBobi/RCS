package com.pinai.rcs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.db.ShelfType;
import com.pinai.rcs.mapper.ShelfMapper;
import com.pinai.rcs.mapper.ShelfTypeMapper;
import com.pinai.rcs.service.ShelfService;
import com.pinai.rcs.service.ShelfTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ShelfTypeServiceImpl extends ServiceImpl<ShelfTypeMapper, ShelfType> implements ShelfTypeService {
    
}
