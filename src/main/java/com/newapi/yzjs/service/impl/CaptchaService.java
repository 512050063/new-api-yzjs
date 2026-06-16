
package com.newapi.yzjs.service.impl;

import com.newapi.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final String KEY_PREFIX = "newapi:captcha:";
    private static final int TTL_SEC = 300;
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CHAR_COUNT = 4;
    private static final String CHARSET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final Random random = new Random();

    public Map<String, String> generate() {
        String key = KEY_PREFIX + UUID.randomUUID().toString().replace("-", "");
        String text = randomText();
        String imageBase64;
        try {
            BufferedImage image = drawImage(text);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            imageBase64 = "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());

            stringRedisTemplate.opsForValue().set(key, text.toLowerCase(), TTL_SEC, TimeUnit.SECONDS);
        } catch (RedisConnectionFailureException e) {
            log.error("Redis unavailable during captcha generate: {}", e.getMessage());
            throw new BusinessException("服务暂时不可用，请稍后重试");
        } catch (Exception e) {
            log.error("Generate captcha failed: {}", e.getMessage());
            throw new BusinessException("生成图形验证码失败，请稍后重试");
        }

        Map<String, String> result = new HashMap<>();
        result.put("captchaKey", key.substring(KEY_PREFIX.length()));
        result.put("imageBase64", imageBase64);
        return result;
    }

    public boolean verify(String captchaKey, String captchaCode) {
        if (captchaKey == null || captchaCode == null) {
            return false;
        }
        String key = KEY_PREFIX + captchaKey;
        try {
            String stored = stringRedisTemplate.opsForValue().get(key);
            if (stored == null || stored.isBlank()) {
                return false;
            }
            boolean matched = stored.trim().equalsIgnoreCase(captchaCode.trim());
            if (matched) {
                stringRedisTemplate.delete(key);
            }
            return matched;
        } catch (RedisConnectionFailureException e) {
            log.error("Redis unavailable during captcha verify: {}", e.getMessage());
            throw new BusinessException("服务暂时不可用，请稍后重试");
        }
    }

    private String randomText() {
        StringBuilder sb = new StringBuilder(CHAR_COUNT);
        for (int i = 0; i < CHAR_COUNT; i++) {
            sb.append(CHARSET.charAt(random.nextInt(CHARSET.length())));
        }
        return sb.toString();
    }

    private BufferedImage drawImage(String text) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setFont(new Font("Arial", Font.BOLD, 28));
        int spacing = WIDTH / (text.length() + 1);
        for (int i = 0; i < text.length(); i++) {
            g.setColor(new Color(random.nextInt(120), random.nextInt(120), random.nextInt(120)));
            int x = spacing * (i + 1) - 12;
            int y = HEIGHT / 2 + 10 + random.nextInt(6) - 3;
            g.drawString(String.valueOf(text.charAt(i)), x, y);
        }

        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                    random.nextInt(WIDTH), random.nextInt(HEIGHT));
        }

        for (int i = 0; i < 80; i++) {
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            g.fillOval(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2, 2);
        }

        g.dispose();
        return image;
    }
}
