
package com.newapi.yzjs.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class LocalCacheService implements CacheService {

    private Cache<String, Object> caffeineCache;
    private final Map<String, Long> expireTimes = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Object>> hashCaches = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        caffeineCache = Caffeine.newBuilder()
                .initialCapacity(100)
                .maximumSize(10000)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .build();
    }

    @Override
    public void set(String key, Object value) {
        caffeineCache.put(key, value);
        expireTimes.remove(key);
    }

    @Override
    public void set(String key, Object value, long ttlSeconds) {
        caffeineCache.put(key, value);
        if (ttlSeconds > 0) {
            expireTimes.put(key, System.currentTimeMillis() + ttlSeconds * 1000);
        } else {
            expireTimes.remove(key);
        }
    }

    @Override
    public Object get(String key) {
        Long expireAt = expireTimes.get(key);
        if (expireAt != null && System.currentTimeMillis() > expireAt) {
            delete(key);
            return null;
        }
        return caffeineCache.getIfPresent(key);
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
        caffeineCache.invalidate(key);
        expireTimes.remove(key);
        hashCaches.remove(key);
        return true;
    }

    @Override
    public boolean exists(String key) {
        return get(key) != null || hashCaches.containsKey(key);
    }

    @Override
    public boolean expire(String key, long ttlSeconds) {
        if (ttlSeconds > 0) {
            expireTimes.put(key, System.currentTimeMillis() + ttlSeconds * 1000);
        } else {
            expireTimes.remove(key);
        }
        return true;
    }

    @Override
    public long getExpire(String key) {
        Long expireAt = expireTimes.get(key);
        if (expireAt == null) {
            return -1;
        }
        long remaining = (expireAt - System.currentTimeMillis()) / 1000;
        return remaining > 0 ? remaining : 0;
    }

    @Override
    public void batchSet(Map<String, Object> keyValueMap) {
        caffeineCache.putAll(keyValueMap);
        keyValueMap.keySet().forEach(expireTimes::remove);
    }

    @Override
    public void batchSet(Map<String, Object> keyValueMap, long ttlSeconds) {
        caffeineCache.putAll(keyValueMap);
        long expireAt = System.currentTimeMillis() + ttlSeconds * 1000;
        keyValueMap.keySet().forEach(key -> expireTimes.put(key, expireAt));
    }

    @Override
    public Map<String, Object> batchGet(Collection<String> keys) {
        Map<String, Object> result = new HashMap<>();
        for (String key : keys) {
            Object value = get(key);
            if (value != null) {
                result.put(key, value);
            }
        }
        return result;
    }

    @Override
    public boolean batchDelete(Collection<String> keys) {
        keys.forEach(this::delete);
        return true;
    }

    @Override
    public boolean hSet(String key, String field, Object value) {
        hashCaches.computeIfAbsent(key, k -> new ConcurrentHashMap<>()).put(field, value);
        return true;
    }

    @Override
    public Object hGet(String key, String field) {
        Map<String, Object> hash = hashCaches.get(key);
        return hash != null ? hash.get(field) : null;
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
        Map<String, Object> hash = hashCaches.get(key);
        return hash != null ? new HashMap<>(hash) : Collections.emptyMap();
    }

    @Override
    public boolean hDelete(String key, String... fields) {
        Map<String, Object> hash = hashCaches.get(key);
        if (hash != null) {
            for (String field : fields) {
                hash.remove(field);
            }
        }
        return true;
    }

    @Override
    public boolean hExists(String key, String field) {
        Map<String, Object> hash = hashCaches.get(key);
        return hash != null && hash.containsKey(field);
    }

    @Override
    public boolean isRedisAvailable() {
        return false;
    }
}
