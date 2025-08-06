package com.pinai.rcs.service;

/**
 * 业务标识缓存服务
 *
 * @author pinai
 * @date 2021/11/30
 */
public interface BusinessIdCacheService {

    /**
     * id ao
     *
     * @param key 关键
     * @return boolean
     */
    boolean idAuto(String key);

    /**
     * 获得业务自动识别
     * 获取业务自动 ID
     *
     * @param key 关键
     * @return boolean
     */
    String getBusinessAutoId(String key);
}
