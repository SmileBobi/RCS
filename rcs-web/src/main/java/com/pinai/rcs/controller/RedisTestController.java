package com.pinai.rcs.controller;

import cn.hutool.json.JSONUtil;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.cache.CacheManager;
import com.pinai.rcs.constant.CacheKeyPrefixEnum;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.req.RedisQueryReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test/redis")
@Slf4j
public class RedisTestController {

    @Autowired
    private CacheManager cacheManager;

    @RequestMapping(value = "/getRKeys", method = RequestMethod.POST)
    public RestResponse<String> getRKeys(@RequestBody User user) {
        Iterable<String> keys = cacheManager.getKeys("");
        List<String> list = new ArrayList<>();
        Iterator<String> iterator = keys.iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            list.add(key);
        }
        return RestResponse.ok(JSONUtil.toJsonStr(list));
    }

    @RequestMapping(value = "/get", method = RequestMethod.POST)
    public RestResponse get(@RequestBody User user) {
        String key = CacheKeyPrefixEnum.USER.getCacheKey(user.getUserName());
        User _user = cacheManager.get(key);
        return RestResponse.ok(_user);
    }

    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public RestResponse add(@RequestBody User user) {
        String rKey = CacheKeyPrefixEnum.USER.getCacheKey(user.getUserName());
        cacheManager.set(rKey, user);
        return RestResponse.OK_VOID;
    }

    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public RestResponse delete(@RequestBody User user) {
        String rKey = CacheKeyPrefixEnum.USER.getCacheKey(user.getUserName());
        cacheManager.delete(rKey);
        return RestResponse.OK_VOID;
    }

    @RequestMapping(value = "/deleteByPrefix", method = RequestMethod.POST)
    public RestResponse deleteByPrefix(@RequestBody User user) {
        cacheManager.deleteByPrefix(CacheKeyPrefixEnum.USER.getPrefix());
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "/getDetail")
    public RestResponse<String> getDetail(@RequestBody RedisQueryReq redisQueryReq) {
        Object obj = cacheManager.get(redisQueryReq.getRedisKey());
        return RestResponse.ok(JSONUtil.toJsonPrettyStr(obj));
    }

    @PostMapping(value = "/hgetDetail")
    public RestResponse<String> hgetDetail(@RequestBody RedisQueryReq redisQueryReq) {
        Map<String, Object> map = cacheManager.getMap(redisQueryReq.getRedisKey());
        return RestResponse.ok(JSONUtil.toJsonPrettyStr(map));
    }

}
