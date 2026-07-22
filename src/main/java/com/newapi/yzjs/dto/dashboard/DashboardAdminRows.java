package com.newapi.yzjs.dto.dashboard;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

public class DashboardAdminRows {

    @Data
    public static class AggregateRow {
        private Long requestCount;
        private BigDecimal quotaUsed;
        private Long tokenUsed;
        private Long promptTokens;
        private Long completionTokens;
        private Long successCount;
        private Long failCount;
        private BigDecimal avgResponseTime;
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class TrendRow extends AggregateRow {
        private String statDate;
        private String modelName;
        private Long activeUserCount;
        private Long newUserCount;
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class ModelRow extends AggregateRow {
        private String statDate;
        private String modelName;
        private Long userCount;
        private BigDecimal amountEstimate;
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class UserRow extends AggregateRow {
        private Long userId;
        private String username;
        private Integer role;
        private Integer status;
        private BigDecimal balance;
        private Long tokenCount;
        private Long lastCallTime;
        private BigDecimal amountEstimate;
    }

    @Data
    public static class RecentCallRow {
        private Long id;
        private Date createdAt;
        private Long userId;
        private String username;
        private String modelName;
        private String channelName;
        private BigDecimal quota;
        private Integer promptTokens;
        private Integer completionTokens;
        private Integer useTime;
        private Integer type;
        private BigDecimal amountEstimate;
    }
}
