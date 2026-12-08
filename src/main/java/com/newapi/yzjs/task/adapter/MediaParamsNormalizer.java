package com.newapi.yzjs.task.adapter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.newapi.yzjs.entity.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 三家媒体平台参考素材参数的统一封装。
 *
 * 调用方只需传通用的 image_urls / video_urls / audio_urls（公网直链数组），
 * 本类按上游协议转换：
 * - 元启：映射到模型详情中 type=upload 的实际参数名（如 images），模型详情动态获取并缓存
 * - 看海：保持 image_urls / video_urls 原样，统一为数组
 * - 灵境 MUX：转换为 content[] 中的 image_url / video_url / audio_url 元素
 *
 * 调用方直接传上游原生参数时不会被覆盖。
 */
@Slf4j
@Component
public class MediaParamsNormalizer {

    public static final String KEY_IMAGE_URLS = "image_urls";
    public static final String KEY_VIDEO_URLS = "video_urls";
    public static final String KEY_AUDIO_URLS = "audio_urls";

    private static final String YUANQI_MODEL_ENDPOINT = "/v1/skills/models/";

    /** channelId:model -> {image: 参数名, video: 参数名, audio: 参数名} */
    private final ConcurrentHashMap<String, Map<String, String>> uploadParamCache = new ConcurrentHashMap<>();

    /** 判断是否为通用素材参数（适配器透传时应跳过，避免与原生字段重复）。 */
    public static boolean isCommonMediaKey(String key) {
        return KEY_IMAGE_URLS.equals(key) || KEY_VIDEO_URLS.equals(key) || KEY_AUDIO_URLS.equals(key);
    }

    // ==================== 元启 ====================

    /**
     * 把通用素材参数写入元启 params。调用方已显式提供原生 upload 参数时不覆盖。
     */
    public void normalizeForYuanqi(JSONObject params, String model, Map<String, Object> request,
                                   Channel channel, TaskUpstreamClient client) {
        if (params == null) return;
        Map<String, String> uploadNames = resolveYuanqiUploadParams(model, channel, client);
        applyYuanqi(params, request, KEY_IMAGE_URLS, uploadNames.get("image"), "images");
        applyYuanqi(params, request, KEY_VIDEO_URLS, uploadNames.get("video"), "videos");
        applyYuanqi(params, request, KEY_AUDIO_URLS, uploadNames.get("audio"), "audios");
    }

    private void applyYuanqi(JSONObject params, Map<String, Object> request,
                             String commonKey, String uploadName, String fallbackName) {
        Object value = request == null ? null : request.get(commonKey);
        if (value == null) return;
        List<String> urls = toStringList(value);
        if (urls.isEmpty()) return;
        String target = StringUtils.hasText(uploadName) ? uploadName : fallbackName;
        if (params.get(target) != null) return;
        JSONArray arr = new JSONArray();
        arr.addAll(urls);
        params.put(target, arr);
    }

    /** 读取元启模型详情，找出各类型 upload 参数名；失败时用默认值且不缓存，便于下次重试。 */
    private Map<String, String> resolveYuanqiUploadParams(String model, Channel channel, TaskUpstreamClient client) {
        Map<String, String> defaults = defaultUploadNames();
        if (!StringUtils.hasText(model) || channel == null || client == null) return defaults;
        String cacheKey = channel.getId() + ":" + model;
        Map<String, String> cached = uploadParamCache.get(cacheKey);
        if (cached != null) return cached;

        try {
            String url = client.resolveUrl(channel, YUANQI_MODEL_ENDPOINT + model);
            UpstreamResponse resp = client.get(channel, url);
            JSONObject detail = resp.json();
            if (!resp.isSuccess() || detail == null) {
                log.warn("获取元启模型详情失败 model={} http={}，使用默认素材参数名", model, resp.getStatusCode());
                return defaults;
            }
            Map<String, String> result = new LinkedHashMap<>(defaults);
            JSONArray params = detail.getJSONArray("params");
            if (params != null) {
                for (int i = 0; i < params.size(); i++) {
                    JSONObject p = params.getJSONObject(i);
                    if (p == null) continue;
                    String name = p.getString("name");
                    if (!StringUtils.hasText(name)) continue;
                    String type = p.getString("type");
                    if (!"upload".equalsIgnoreCase(type) && !StringUtils.hasText(p.getString("upload_role"))) continue;
                    String category = categorizeYuanqiUpload(p);
                    if (category != null) result.put(category, name);
                }
            }
            uploadParamCache.put(cacheKey, result);
            return result;
        } catch (Exception e) {
            log.warn("获取元启模型详情异常 model={} error={}，使用默认素材参数名", model, e.getMessage());
            return defaults;
        }
    }

    private Map<String, String> defaultUploadNames() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("image", "images");
        m.put("video", "videos");
        m.put("audio", "audios");
        return m;
    }

    private String categorizeYuanqiUpload(JSONObject p) {
        String name = p.getString("name");
        String role = p.getString("upload_role");
        String text = (name + " " + (role == null ? "" : role)).toLowerCase(Locale.ROOT);
        if (text.contains("audio") || text.contains("音频") || text.contains("声音")) return "audio";
        if (text.contains("video") || text.contains("视频") || text.contains("clip")) return "video";
        if (text.contains("image") || text.contains("img") || text.contains("图")) return "image";
        JSONObject limits = p.getJSONObject("upload_limits");
        if (limits != null) {
            JSONArray formats = limits.getJSONArray("格式");
            if (formats != null && !formats.isEmpty()) {
                String all = formats.toJSONString().toLowerCase(Locale.ROOT);
                if (all.contains("mp4") || all.contains("mov") || all.contains("webm")) return "video";
                if (all.contains("mp3") || all.contains("wav") || all.contains("ogg") || all.contains("m4a")) return "audio";
                return "image";
            }
        }
        return null;
    }

    // ==================== 看海 ====================

    /** 看海直接接受 image_urls / video_urls，统一为数组即可。 */
    public void normalizeForKanhai(Map<String, Object> request) {
        if (request == null) return;
        normalizeArrayField(request, KEY_IMAGE_URLS);
        normalizeArrayField(request, KEY_VIDEO_URLS);
        normalizeArrayField(request, KEY_AUDIO_URLS);
    }

    private void normalizeArrayField(Map<String, Object> request, String key) {
        Object value = request.get(key);
        if (value == null) return;
        request.put(key, toStringList(value));
    }

    // ==================== 灵境 MUX ====================

    /**
     * 把通用素材参数转换为灵境 MUX 的 content[] 元素。
     * 返回转换后的请求体 JSON；无通用参数时返回原始字符串。
     */
    public String normalizeForMux(String requestBody) {
        if (!StringUtils.hasText(requestBody)) return requestBody;
        try {
            JSONObject body = JSON.parseObject(requestBody);
            if (body == null) return requestBody;
            JSONArray content = body.getJSONArray("content");
            if (content == null) {
                content = new JSONArray();
                body.put("content", content);
            }
            boolean changed = false;
            changed |= appendMuxContent(content, body.remove(KEY_IMAGE_URLS), "image_url", "reference_image");
            changed |= appendMuxContent(content, body.remove(KEY_VIDEO_URLS), "video_url", "reference_video");
            changed |= appendMuxContent(content, body.remove(KEY_AUDIO_URLS), "audio_url", "reference_audio");
            return changed ? body.toJSONString() : requestBody;
        } catch (Exception e) {
            log.warn("灵境 MUX 素材参数转换失败，使用原始请求体: {}", e.getMessage());
            return requestBody;
        }
    }

    private boolean appendMuxContent(JSONArray content, Object value, String type, String role) {
        if (value == null) return false;
        List<String> urls = toStringList(value);
        if (urls.isEmpty()) return false;
        for (String url : urls) {
            if (!StringUtils.hasText(url)) continue;
            JSONObject inner = new JSONObject();
            inner.put("url", url);
            JSONObject item = new JSONObject();
            item.put("type", type);
            item.put("role", role);
            item.put(type, inner);
            content.add(item);
        }
        return true;
    }

    // ==================== 通用工具 ====================

    private List<String> toStringList(Object value) {
        List<String> result = new ArrayList<>();
        if (value == null) return result;
        if (value instanceof String) {
            String s = ((String) value).trim();
            if (!StringUtils.hasText(s)) return result;
            if (s.startsWith("[")) {
                try {
                    JSONArray arr = JSON.parseArray(s);
                    if (arr != null) {
                        for (int i = 0; i < arr.size(); i++) {
                            String item = arr.getString(i);
                            if (StringUtils.hasText(item)) result.add(item);
                        }
                        return result;
                    }
                } catch (Exception ignored) {
                }
            }
            result.add(s);
        } else if (value instanceof Iterable) {
            for (Object item : (Iterable<?>) value) {
                if (item == null) continue;
                String s = String.valueOf(item).trim();
                if (StringUtils.hasText(s)) result.add(s);
            }
        } else if (value instanceof Object[]) {
            for (Object item : (Object[]) value) {
                if (item == null) continue;
                String s = String.valueOf(item).trim();
                if (StringUtils.hasText(s)) result.add(s);
            }
        } else {
            result.add(String.valueOf(value));
        }
        return result;
    }
}
