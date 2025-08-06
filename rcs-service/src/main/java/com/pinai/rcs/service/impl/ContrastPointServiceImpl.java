package com.pinai.rcs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.db.ContrastPoint;
import com.pinai.rcs.mapper.AmrMapMapper;
import com.pinai.rcs.mapper.ContrastPointMapper;
import com.pinai.rcs.service.AmrMapService;
import com.pinai.rcs.service.ContrastPointService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ContrastPointServiceImpl extends ServiceImpl<ContrastPointMapper, ContrastPoint> implements ContrastPointService {

}
