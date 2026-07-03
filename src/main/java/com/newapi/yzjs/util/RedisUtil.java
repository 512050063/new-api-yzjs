package com.newapi.yzjs.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.redisson.api.*;

import java.time.Duration;
import java.time.LocalDate;

/**
 * @author LuHengGuang
 * @since 2024-12-24 下午4:19
 * @description redis 工具类
 **/
@SuppressWarnings(value = {"rawtypes","unused"})
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RedisUtil {

    private static final RedissonClient CLIENT = SpringUtil.getBean(RedissonClient.class);

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     */
    public static <T> void setCacheObject(final String key, final T value) {
        setCacheObject(key, value, false);
    }

    /**
     * 缓存基本的对象，保留当前对象 TTL 有效期
     *
     * @param key       缓存的键值
     * @param value     缓存的值
     * @param isSaveTtl 是否保留TTL有效期(例如: set之前ttl剩余90 set之后还是为90)
     * @since Redis 6.X 以上使用 setAndKeepTTL 兼容 5.X 方案
     */
    public static <T> void setCacheObject(final String key, final T value, final boolean isSaveTtl) {
        RBucket<T> bucket = CLIENT.getBucket(key);
        if (isSaveTtl) {
            try {
                bucket.setAndKeepTTL(value);
            } catch (Exception e) {
                long timeToLive = bucket.remainTimeToLive();
                if (timeToLive == -1) {
                    setCacheObject(key, value);
                } else {
                    setCacheObject(key, value, Duration.ofMillis(timeToLive));
                }
            }
        } else {
            bucket.set(value);
        }
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key      缓存的键值
     * @param value    缓存的值
     * @param duration 时间
     */
    public static <T> void setCacheObject(final String key, final T value, final Duration duration) {
        RBatch batch = CLIENT.createBatch();
        RBucketAsync<T> bucket = batch.getBucket(key);
        bucket.setAsync(value);
        bucket.expireAsync(duration);
        batch.execute();
    }

    /**
     * 设置有效时间
     *
     * @param key      Redis键
     * @param duration 超时时间
     */
    public static void expire(final String key, final Duration duration) {
        RBucket rBucket = CLIENT.getBucket(key);
        rBucket.expire(duration);
    }

    /**
     * 获得缓存的基本对象。
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
    public static <T> T getCacheObject(final String key) {
        RBucket<T> rBucket = CLIENT.getBucket(key);
        return rBucket.get();
    }

    /**
     * 获得key剩余存活时间
     *
     * @param key 缓存键值
     * @return 剩余存活时间
     */
    public static <T> long getTimeToLive(final String key) {
        RBucket<T> rBucket = CLIENT.getBucket(key);
        return rBucket.remainTimeToLive();
    }

    /**
     * 删除单个对象
     *
     * @param key 缓存的键值
     */
    public static void deleteObject(final String key) {
        CLIENT.getBucket(key).delete();
    }

    /**
     * 检查redis中是否存在key
     *
     * @param key 键
     */
    public static Boolean hasKey(String key) {
        RKeys rKeys = CLIENT.getKeys();
        return rKeys.countExists(key) > 0;
    }

    /**
     * 记录用户访问次数 (PV) 和独立访客数 (UV)
     * Redis 数据保留 45 天
     */
    public static void recordVisit(Long userId) {
        // 获取 Redis 中对应日期的 PV 计数器
        RAtomicLong pvCounter = CLIENT.getAtomicLong("pv:" + DateUtil.today());
        // 自增 PV 值,每次访问增加 1
        pvCounter.incrementAndGet();
        // 设置过期时间 30 天
        pvCounter.expire(Duration.ofDays(45));
        // 统计 UV（独立访客）
        RSet<String> userSet = CLIENT.getSet("uv:" + DateUtil.today());
        // 将用户 ID 加入 Set，Set 会自动去重
        userSet.add(String.valueOf(userId));
        userSet.expire(Duration.ofDays(45));
    }

    /**
     * 获取今日 PV（访问次数）
     */
    public static long getTodayPV() {
        return CLIENT.getAtomicLong("pv:" + DateUtil.today()).get();
    }

    /**
     * 获取昨日 PV（访问次数）
     */
    public static long getYesterdayPV() {
        // 获取昨日日期,格式化为 YYYY-MM-DD
        String yesterday = DateUtil.yesterday().toString("yyyy-MM-dd");
        String pvKey = "pv:" + yesterday;
        return CLIENT.getAtomicLong(pvKey).get();
    }

    /**
     * 获取最近 N 天的 PV（访问次数）总和
     */
    public static long getRecentPV(int days) {
        // 获取当前日期,并计算 N 天之前的日期
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        long totalPV = 0;
        // 遍历最近 N 天的日期
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            String pvKey = "pv:" + date;
            // 获取当天的 PV 计数器
            RAtomicLong pvCounter = CLIENT.getAtomicLong(pvKey);
            // 获取该日期的 PV 值并累加
            totalPV += pvCounter.get();
        }
        return totalPV;
    }

    /**
     * 获取今日 UV（独立访客数）
     */
    public static long getTodayUV() {
        return CLIENT.getSet("uv:" + DateUtil.today()).size();
    }

    /**
     * 获取昨日 UV（独立访客数）
     */
    public static long getYesterdayUV() {
        // 获取昨日日期,格式化为 YYYY-MM-DD
        String yesterday = DateUtil.yesterday().toString("yyyy-MM-dd");
        String uvKey = "uv:" + yesterday;
        return CLIENT.getSet(uvKey).size();
    }

    /**
     * 获取最近 N 天的 UV（独立访客数）总和
     */
    public static long getRecentUV(int days) {
        // 获取当前日期,并计算 N 天之前的日期
        LocalDate startDate = LocalDate.now().minusDays(days);
        long totalUV = 0;
        // 遍历最近 N 天的日期
        for (int i = 0; i < days; i++) {
            String uvKey = "uv:" + startDate.plusDays(i);
            // 获取该日期的 PV 值并累加
            totalUV += CLIENT.getSet(uvKey).size();
        }
        return totalUV;
    }

}