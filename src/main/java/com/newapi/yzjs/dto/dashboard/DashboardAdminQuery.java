package com.newapi.yzjs.dto.dashboard;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;

@Data
public class DashboardAdminQuery {

    private static final Set<String> METRICS = Set.of("requests", "tokens", "quota", "amount");

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 100;
    public static final int MAX_RANGE_DAYS = 90;
    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private Long startTime;
    private Long endTime;
    private String metric = "quota";
    private String modelName;
    private String username;
    private Integer role;
    private Integer status;
    private Integer page = DEFAULT_PAGE;
    private Integer size = DEFAULT_SIZE;
    private String sortBy = "quota";
    private String sortOrder = "desc";

    public void normalize() {
        long now = System.currentTimeMillis() / 1000;
        if (endTime == null) {
            endTime = now;
        }
        if (startTime == null) {
            startTime = endTime - 7L * 86400L;
        }
        if (page == null || page < 1) {
            page = DEFAULT_PAGE;
        }
        if (size == null || size < 1) {
            size = DEFAULT_SIZE;
        }
        if (size > MAX_SIZE) {
            size = MAX_SIZE;
        }
        if (sortOrder == null || !"asc".equalsIgnoreCase(sortOrder)) {
            sortOrder = "desc";
        } else {
            sortOrder = "asc";
        }
        if (metric == null || !METRICS.contains(metric)) {
            metric = "quota";
        }
    }

    public void validateTimeRange() {
        normalize();
        if (endTime < startTime) {
            throw new IllegalArgumentException("结束时间不能早于开始时间");
        }
        long days = Math.max(1, (endTime - startTime + 86399L) / 86400L);
        if (days > MAX_RANGE_DAYS) {
            throw new IllegalArgumentException("查询范围不能超过 90 天");
        }
    }

    public String startDate() {
        validateTimeRange();
        return Instant.ofEpochSecond(startTime).atZone(ZONE).toLocalDate().toString();
    }

    public String endDate() {
        validateTimeRange();
        return Instant.ofEpochSecond(endTime).atZone(ZONE).toLocalDate().toString();
    }

    public String todayDate() {
        return LocalDate.now(ZONE).toString();
    }

    public int offset() {
        normalize();
        return (page - 1) * size;
    }
}
