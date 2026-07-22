package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("dashboard_usage_stats")
@Schema(description = "数据看板用量统计")
public class DashboardUsageStats implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("id")
    @Schema(description = "主键")
    private Long id;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField("username")
    @Schema(description = "用户名")
    private String username;

    @TableField("model_name")
    @Schema(description = "模型名称")
    private String modelName;

    @TableField("stat_date")
    @Schema(description = "统计日期")
    private String statDate;

    @TableField("stat_year")
    @Schema(description = "年")
    private Integer statYear;

    @TableField("stat_month")
    @Schema(description = "月")
    private Integer statMonth;

    @TableField("stat_day")
    @Schema(description = "日")
    private Integer statDay;

    @TableField("granularity")
    @Schema(description = "聚合粒度")
    private String granularity;

    @TableField("request_count")
    @Schema(description = "请求次数")
    private Long requestCount;

    @TableField("quota_used")
    @Schema(description = "消耗额度")
    private BigDecimal quotaUsed;

    @TableField("token_used")
    @Schema(description = "Token总量")
    private Long tokenUsed;

    @TableField("prompt_tokens")
    @Schema(description = "输入Token")
    private Long promptTokens;

    @TableField("completion_tokens")
    @Schema(description = "输出Token")
    private Long completionTokens;

    @TableField("success_count")
    @Schema(description = "成功次数")
    private Long successCount;

    @TableField("fail_count")
    @Schema(description = "失败次数")
    private Long failCount;

    @TableField("avg_response_time")
    @Schema(description = "平均响应时间(ms)")
    private BigDecimal avgResponseTime;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private Date createdAt;

    @TableField("updated_at")
    @Schema(description = "更新时间")
    private Date updatedAt;
}
