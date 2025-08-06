package com.pinai.rcs.config;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.util.SaFoxUtil;
import cn.hutool.core.collection.ListUtil;
import com.pinai.rcs.common.cache.CacheManager;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class SaTokenCacheConfig implements SaTokenDao {

    @Autowired
    private CacheManager cacheManager;


    @Override
    public String get(String key) {
        return cacheManager.get(key);
    }

    @Override
    public void set(String key, String value, long timeout) {
        if (timeout == 0 || timeout <= SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            cacheManager.set(key, value);
        } else {
            cacheManager.set(key, value, timeout, TimeUnit.SECONDS);
        }
    }

    @Override
    public void update(String key, String value) {
        long expire = getTimeout(key);
        if (expire == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        this.set(key, value, expire);
    }

    @Override
    public void delete(String key) {
        cacheManager.delete(key);
    }

    @Override
    public long getTimeout(String key) {
        return cacheManager.getIdleTime(key);
    }

    @Override
    public void updateTimeout(String key, long timeout) {
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            long expire = getTimeout(key);
            if (expire == SaTokenDao.NEVER_EXPIRE) {
                // 如果其已经设置为永久，则不作任何处理
            } else {
                this.set(key, this.get(key), timeout);
            }
        }
        cacheManager.expire(key, timeout, TimeUnit.SECONDS);
    }

    @Override
    public Object getObject(String key) {
        return cacheManager.get(key);
    }

    @Override
    public void setObject(String key, Object object, long timeout) {
        if (timeout == 0 || timeout <= SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            cacheManager.set(key, object);
        } else {
            cacheManager.set(key, object, timeout, TimeUnit.SECONDS);
        }
    }

    @Override
    public void updateObject(String key, Object object) {
        long expire = getObjectTimeout(key);
        if (expire == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        this.setObject(key, object, expire);
    }

    @Override
    public void deleteObject(String key) {
        cacheManager.delete(key);
    }

    @Override
    public long getObjectTimeout(String key) {
        return cacheManager.getIdleTime(key);
    }

    @Override
    public void updateObjectTimeout(String key, long timeout) {
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            long expire = getObjectTimeout(key);
            if (expire == SaTokenDao.NEVER_EXPIRE) {
            } else {
                this.setObject(key, this.getObject(key), timeout);
            }
            return;
        }
        cacheManager.expire(key, timeout, TimeUnit.SECONDS);
    }

    @Override
    public List<String> searchData(String prefix, String keyword, int start, int size) {
        Iterable<String> keys = cacheManager.getKeys(prefix, keyword);
        List<String> list = ListUtil.toList(keys);
        return SaFoxUtil.searchList(list, start, size);
    }
}
