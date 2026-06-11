
package com.newapi.yzjs.cache;


import com.newapi.yzjs.config.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

@Slf4j
@Service
@Primary
public class SmartCacheService implements CacheService {

    private final CacheService localCacheService;
    private final Config config;

    @Autowired
    public SmartCacheService(
            CacheService localCacheService,
            Config config) {
        this.localCacheService = localCacheService;
        this.config = config;
    }

    private CacheService getCacheService() {
        return localCacheService;
    }

    @Override
    public void set(String key, Object value) {
        getCacheService().set(key, value);
    }

    @Override
    public void set(String key, Object value, long ttlSeconds) {
        getCacheService().set(key, value, ttlSeconds);
    }

    @Override
    public Object get(String key) {
        return getCacheService().get(key);
    }

    @Override
    public <T> T get(String key, Class<T> clazz) {
        return getCacheService().get(key, clazz);
    }

    @Override
    public boolean delete(String key) {
        return getCacheService().delete(key);
    }

    @Override
    public boolean exists(String key) {
        return getCacheService().exists(key);
    }

    @Override
    public boolean expire(String key, long ttlSeconds) {
        return getCacheService().expire(key, ttlSeconds);
    }

    @Override
    public long getExpire(String key) {
        return getCacheService().getExpire(key);
    }

    @Override
    public void batchSet(Map<String, Object> keyValueMap) {
        getCacheService().batchSet(keyValueMap);
    }

    @Override
    public void batchSet(Map<String, Object> keyValueMap, long ttlSeconds) {
        getCacheService().batchSet(keyValueMap, ttlSeconds);
    }

    @Override
    public Map<String, Object> batchGet(Collection<String> keys) {
        return getCacheService().batchGet(keys);
    }

    @Override
    public boolean batchDelete(Collection<String> keys) {
        return getCacheService().batchDelete(keys);
    }

    @Override
    public boolean hSet(String key, String field, Object value) {
        return getCacheService().hSet(key, field, value);
    }

    @Override
    public Object hGet(String key, String field) {
        return getCacheService().hGet(key, field);
    }

    @Override
    public <T> T hGet(String key, String field, Class<T> clazz) {
        return getCacheService().hGet(key, field, clazz);
    }

    @Override
    public Map<String, Object> hGetAll(String key) {
        return getCacheService().hGetAll(key);
    }

    @Override
    public boolean hDelete(String key, String... fields) {
        return getCacheService().hDelete(key, fields);
    }

    @Override
    public boolean hExists(String key, String field) {
        return getCacheService().hExists(key, field);
    }

    @Override
    public boolean isRedisAvailable() {
        return false;
    }
}
