package com.pinai.rcs.common.config;

import com.google.common.collect.Maps;
import com.pinai.rcs.common.constant.CacheableKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.config.Config;
import org.redisson.spring.cache.CacheConfig;
import org.redisson.spring.cache.RedissonSpringCacheManager;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * redis配置
 *
 * @author pinai
 * @date 2021/11/30
 */
@Configuration
@Slf4j
public class RedisConfig {

    private final String REDISSON_PREFIX = "redis://";
    private final RedisProperties redisProperties;

    public RedisConfig(RedisProperties redisProperties) {
        this.redisProperties = redisProperties;
    }

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        String url = REDISSON_PREFIX + redisProperties.getHost() + ":" + redisProperties.getPort();
        config.useSingleServer()
                .setAddress(url)
                .setPassword(redisProperties.getPassword())
                .setDatabase(redisProperties.getDatabase());
        config.setCodec(new JsonJacksonCodec());
        try {
            return Redisson.create(config);
        } catch (Exception e) {
            log.error("RedissonClient init redis url : [{}], Exception : ", url, e);
            return null;
        }
    }

    @Bean
    public CacheManager redissonManager(RedissonClient redissonClient) {
        Map<String, CacheConfig> config = Maps.newHashMap();
        // 过期时间ttl为24分钟，同时最长空闲时maxIdleTime为12分钟。
        config.put(CacheableKeyConstant.USER_ROLE, new CacheConfig(2 * 60 * 60 * 1000, 1 * 60 * 1000));
        config.put(CacheableKeyConstant.ROLE_PERMISSION, new CacheConfig(2 * 60 * 60 * 1000, 1 * 60 * 1000));
        config.put(CacheableKeyConstant.INTERCEPT_PERMISSION, new CacheConfig(2 * 60 * 60 * 1000, 1 * 60 * 1000));
        return new RedissonSpringCacheManager(redissonClient, config, new JsonJacksonCodec());
    }

}
