

package com.newapi.yzjs.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newapi.yzjs.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.Map;

/**
 * 通用工具类
 */
@Slf4j
public class CommonUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private CommonUtil() {
    }

    /**
     * 将对象转换为 JSON 字符串
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("Object to json error", e);
            return null;
        }
    }

    /**
     * 将 JSON 字符串转换为对象
     */
    public static <T> T toObject(String json, Class<T> clazz) {
        if (StringUtil.isEmpty(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            log.error("Json to object error", e);
            return null;
        }
    }

    /**
     * 将 Map 转换为 JSON 字符串
     */
    public static String mapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            log.error("Map to json error", e);
            return null;
        }
    }

    /**
     * 将 JSON 字符串转换为 Map
     */
    public static Map<String, Object> jsonToMap(String json) {
        if (StringUtil.isEmpty(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("Json to map error", e);
            return null;
        }
    }

    /**
     * 将对象转换为 Map
     */
    public static Map<String, Object> objectToMap(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.convertValue(obj, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("Object to map error", e);
            return null;
        }
    }

    /**
     * 将 Map 转换为对象
     */
    public static <T> T mapToObject(Map<String, Object> map, Class<T> clazz) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.convertValue(map, clazz);
        } catch (Exception e) {
            log.error("Map to object error", e);
            return null;
        }
    }

    /**
     * 获取当前时间戳（秒）
     */
    public static long getTimestamp() {
        return System.currentTimeMillis()/1000;
    }

    /**
     * 获取当前时间戳（毫秒）
     */
    public static long getTimestampMs() {
        return System.currentTimeMillis();
    }

    /**
     * 生成 UUID（不含横杠的 UUID
     */
    public static String generateUUID() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }
}
