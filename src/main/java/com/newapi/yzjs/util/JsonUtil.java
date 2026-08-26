
package com.newapi.yzjs.util;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
public class JsonUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();;

    public static String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Object to json error", e);
            return JSONUtil.toJsonStr(obj);
        }
    }

    public static String toJsonNON_NULL(Object obj) {
        if (obj == null) {
            return null;
        }
        ObjectMapper objectMapper = new ObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Object to json error", e);
            return JSONUtil.toJsonStr(obj);
        }
    }

    public static <T> T toObject(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Json to object error", e);
            return JSONUtil.toBean(json, clazz);
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return toObject(json, clazz);
    }

    public static <T> List<T> toList(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            TypeFactory typeFactory = objectMapper.getTypeFactory();
            return objectMapper.readValue(json, typeFactory.constructCollectionType(List.class, clazz));
        } catch (JsonProcessingException e) {
            log.error("Json to list error", e);
            return JSONUtil.toList(json, clazz);
        }
    }

    public static Map<String, Object> toMap(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            TypeFactory typeFactory = objectMapper.getTypeFactory();
            return objectMapper.readValue(json, typeFactory.constructMapType(Map.class, String.class, Object.class));
        } catch (JsonProcessingException e) {
            log.error("Json to map error", e);
            return JSONUtil.toBean(json, Map.class);
        }
    }

    public static byte[] toBytes(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsBytes(obj);
        } catch (JsonProcessingException e) {
            log.error("Object to bytes error", e);
            return JSONUtil.toJsonStr(obj).getBytes();
        }
    }

    public static boolean isJson(String json) {
        return JSONUtil.isJson(json);
    }

    public static boolean isJsonArray(String json) {
        return JSONUtil.isJsonArray(json);
    }

    public static boolean isJsonObject(String json) {
        return JSONUtil.isJsonObj(json);
    }

    public static String getJsonType(String json) {
        if (json == null || json.isEmpty()) {
            return "unknown";
        }
        String trimmed = json.trim();
        if (trimmed.isEmpty()) {
            return "unknown";
        }
        char firstChar = trimmed.charAt(0);
        switch (firstChar) {
            case '{':
                return "object";
            case '[':
                return "array";
            case '"':
                return "string";
            case 't':
            case 'f':
                return "boolean";
            case 'n':
                return "null";
            default:
                return "number";
        }
    }

    public static String jsonRawMessageToString(String json) {
        if (json == null || json.isEmpty()) {
            return "";
        }
        String trimmed = json.trim();
        if (trimmed.isEmpty() || "null".equals(trimmed)) {
            return "";
        }
        if (trimmed.charAt(0) != '"') {
            return trimmed;
        }
        try {
            return toObject(trimmed, String.class);
        } catch (Exception e) {
            return trimmed;
        }
    }
}

