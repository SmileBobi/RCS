package com.pinai.rcs.service.impl;

import com.pinai.rcs.common.cache.CacheManager;
import com.pinai.rcs.service.BusinessIdCacheService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 业务标识缓存服务impl
 *
 * @author pinai
 * @date 2021/11/30
 */
public class BusinessIdCacheServiceImpl implements BusinessIdCacheService {

    @Autowired
    private CacheManager cacheManager;

    private final static String template = "%05d";


    @Override
    public boolean idAuto(String key) {
        return Boolean.FALSE;
    }

    @Override
    public String getBusinessAutoId(String key) {
        return String.format(template, cacheManager.get(key));
    }
}
