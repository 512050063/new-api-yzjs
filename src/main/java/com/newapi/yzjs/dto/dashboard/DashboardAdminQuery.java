package com.newapi.yzjs.dto.dashboard;



import com.alibaba.fastjson2.util.DateUtils;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.Set;

@Data
public class DashboardAdminQuery {

    private static final Set<String> METRICS = Set.of("requests", "tokens", "quota", "amount");

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 100;
    public static final int MAX_RANGE_DAYS = 90;
    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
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
        Date now = new Date();
        if (endTime == null) {
            endTime = now;
        }
        if (startTime == null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(now);
            calendar.add(Calendar.DATE, -7);
            startTime = calendar.getTime();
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



    public String startDate() {
        return DateUtils.format(startTime);
    }

    public String endDate() {
        return DateUtils.format(endTime);
    }

    public String todayDate() {
        return LocalDate.now(ZONE).toString();
    }

    public int offset() {
        normalize();
        return (page - 1) * size;
    }
}
