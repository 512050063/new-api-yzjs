
package com.newapi.yzjs.cache;

import java.util.Collection;
import java.util.Map;

public interface CacheService {

    void set(String key, Object value);

    void set(String key, Object value, long ttlSeconds);

    Object get(String key);

    <T> T get(String key, Class<T> clazz);

    boolean delete(String key);

    boolean exists(String key);

    boolean expire(String key, long ttlSeconds);

    long getExpire(String key);

    void batchSet(Map<String, Object> keyValueMap);

    void batchSet(Map<String, Object> keyValueMap, long ttlSeconds);

    Map<String, Object> batchGet(Collection<String> keys);

    boolean batchDelete(Collection<String> keys);

    boolean hSet(String key, String field, Object value);

    Object hGet(String key, String field);

    <T> T hGet(String key, String field, Class<T> clazz);

    Map<String, Object> hGetAll(String key);

    boolean hDelete(String key, String... fields);

    boolean hExists(String key, String field);

    boolean isRedisAvailable();
}
