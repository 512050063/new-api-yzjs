
package com.newapi.yzjs.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
//@Service
public class RedisCacheService implements CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public RedisCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    @Override
    public void set(String key, Object value, long ttlSeconds) {
        if (ttlSeconds > 0) {
            redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
        } else {
            set(key, value);
        }
    }

    @Override
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public <T> T get(String key, Class<T> clazz) {
        Object value = get(key);
        if (value == null) {
            return null;
        }
        return (T) value;
    }

    @Override
    public boolean delete(String key) {
        Boolean result = redisTemplate.delete(key);
        return result != null && result;
    }

    @Override
    public boolean exists(String key) {
        Boolean result = redisTemplate.hasKey(key);
        return result != null && result;
    }

    @Override
    public boolean expire(String key, long ttlSeconds) {
        Boolean result = redisTemplate.expire(key, ttlSeconds, TimeUnit.SECONDS);
        return result != null && result;
    }

    @Override
    public long getExpire(String key) {
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        return ttl != null ? ttl : -1;
    }

    @Override
    public void batchSet(Map<String, Object> keyValueMap) {
        redisTemplate.opsForValue().multiSet(keyValueMap);
    }

    @Override
    public void batchSet(Map<String, Object> keyValueMap, long ttlSeconds) {
        if (ttlSeconds <= 0) {
            batchSet(keyValueMap);
            return;
        }
        keyValueMap.forEach((key, value) -> set(key, value, ttlSeconds));
    }

    @Override
    public Map<String, Object> batchGet(Collection<String> keys) {
        List<Object> values = redisTemplate.opsForValue().multiGet(keys);
        Map<String, Object> result = new HashMap<>();
        int index = 0;
        for (String key : keys) {
            if (values != null && index < values.size()) {
                Object value = values.get(index);
                if (value != null) {
                    result.put(key, value);
                }
            }
            index++;
        }
        return result;
    }

    @Override
    public boolean batchDelete(Collection<String> keys) {
        Long count = redisTemplate.delete(keys);
        return count != null && count > 0;
    }

    @Override
    public boolean hSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
        return true;
    }

    @Override
    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }

    @Override
    public <T> T hGet(String key, String field, Class<T> clazz) {
        Object value = hGet(key, field);
        if (value == null) {
            return null;
        }
        return (T) value;
    }

    @Override
    public Map<String, Object> hGetAll(String key) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        Map<String, Object> result = new HashMap<>();
        if (entries != null) {
            entries.forEach((k, v) -> result.put(k.toString(), v));
        }
        return result;
    }

    @Override
    public boolean hDelete(String key, String... fields) {
        Long count = redisTemplate.opsForHash().delete(key, (Object[]) fields);
        return count != null && count > 0;
    }

    @Override
    public boolean hExists(String key, String field) {
        Boolean result = redisTemplate.opsForHash().hasKey(key, field);
        return result != null && result;
    }

    @Override
    public boolean isRedisAvailable() {
        try {
            redisTemplate.hasKey("health_check");
            return true;
        } catch (Exception e) {
            log.warn("Redis not available: {}", e.getMessage());
            return false;
        }
    }
}
