
package com.newapi.yzjs.service.impl;

import com.alibaba.fastjson2.JSON;
import com.newapi.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final String KEY_PREFIX = "newapi:verify:";
    private static final String RECENT_SUFFIX = ":recent";
    private static final String IP_PREFIX = "newapi:verify:ip:";
    private static final String DAY_PREFIX = "newapi:verify:day:";

    private static final int CODE_TTL_SEC = 600;
    private static final int RECENT_COOL_SEC = 60;
    private static final int IP_TTL_SEC = 3600;
    private static final int DAY_TTL_SEC = 86400;
    private static final int IP_MAX_PER_HOUR = 20;
    private static final int EMAIL_MAX_PER_DAY = 50;

    private final Random random = new Random();

    public String generateAndStore(String email, String scene, String ip) {
        String code = generateCode();
        String key = buildKey(scene, email);
        String recentKey = key + RECENT_SUFFIX;
        String ipKey = IP_PREFIX + (ip == null ? "unknown" : ip);
        String dayKey = DAY_PREFIX + email;

        try {
            Boolean recentExists = stringRedisTemplate.hasKey(recentKey);
            if (Boolean.TRUE.equals(recentExists)) {
                throw new BusinessException("请在 60 秒后再次获取验证码");
            }

            Long ipCount = stringRedisTemplate.opsForValue().increment(ipKey);
            if (ipCount != null && ipCount == 1) {
                stringRedisTemplate.expire(ipKey, IP_TTL_SEC, TimeUnit.SECONDS);
            }
            if (ipCount != null && ipCount > IP_MAX_PER_HOUR) {
                throw new BusinessException("当前 IP 请求过于频繁，请稍后重试");
            }

            Long dayCount = stringRedisTemplate.opsForValue().increment(dayKey);
            if (dayCount != null && dayCount == 1) {
                stringRedisTemplate.expire(dayKey, DAY_TTL_SEC, TimeUnit.SECONDS);
            }
            if (dayCount != null && dayCount > EMAIL_MAX_PER_DAY) {
                throw new BusinessException("该邮箱今日请求次数已达上限");
            }

            Map<String, Object> payload = new HashMap<>();
            payload.put("code", code);
            payload.put("expireAt", System.currentTimeMillis()/1000+ CODE_TTL_SEC);
            stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(payload), CODE_TTL_SEC, TimeUnit.SECONDS);
            stringRedisTemplate.opsForValue().set(recentKey, "1", RECENT_COOL_SEC, TimeUnit.SECONDS);

            log.info("Verification code stored for scene={}, email={}", scene, maskEmail(email));
            return code;
        } catch (RedisConnectionFailureException e) {
            log.error("Redis unavailable during code generate: {}", e.getMessage());
            throw new BusinessException("服务暂时不可用，请稍后重试");
        }
    }

    public boolean verify(String email, String scene, String code) {
        if (email == null || code == null) {
            return false;
        }
        String key = buildKey(scene, email);
        try {
            String json = stringRedisTemplate.opsForValue().get(key);
            if (json == null || json.isBlank()) {
                return false;
            }
            Map<?, ?> payload = JSON.parseObject(json, Map.class);
            Object storedCode = payload.get("code");
            if (storedCode == null) {
                return false;
            }
            boolean matched = storedCode.toString().equals(code);
            if (matched) {
                stringRedisTemplate.delete(key);
                log.info("Verification code consumed for scene={}, email={}", scene, maskEmail(email));
            }
            return matched;
        } catch (RedisConnectionFailureException e) {
            log.error("Redis unavailable during code verify: {}", e.getMessage());
            throw new BusinessException("服务暂时不可用，请稍后重试");
        }
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String buildKey(String scene, String email) {
        return KEY_PREFIX + (scene == null ? "unknown" : scene.toLowerCase()) + ":" + (email == null ? "" : email);
    }

    private String maskEmail(String email) {
        if (email == null) {
            return "";
        }
        int at = email.indexOf('@');
        if (at <= 1) {
            return email;
        }
        String user = email.substring(0, at);
        String domain = email.substring(at);
        int visible = Math.min(3, user.length());
        return user.substring(0, visible) + "***" + domain;
    }
}
