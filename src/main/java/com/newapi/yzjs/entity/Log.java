package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("logs")
@Schema(description = "日志")
public class Log implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日志ID")
    private Long id;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Integer userId;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private Date createdAt;

    @TableField("type")
    @Schema(description = "类型")
    private Integer type;

//    @TableField("in_content")
//    @Schema(description = "内容")
//    private String inContent;

    @TableField("content")
    @Schema(description = "内容")
    private String content;

    @TableField("username")
    @Schema(description = "用户名")
    private String username;

    @TableField("token_name")
    @Schema(description = "令牌名称")
    private String tokenName;

    @TableField("model_name")
    @Schema(description = "模型名称")
    private String modelName;

    @TableField("quota")
    @Schema(description = "配额")
    private BigDecimal quota;

    @TableField("prompt_tokens")
    @Schema(description = "提示词Token数")
    private Integer promptTokens;

    @TableField("completion_tokens")
    @Schema(description = "完成词Token数")
    private Integer completionTokens;

    @TableField("cache_read_tokens")
    @Schema(description = "缓存读取Token数")
    private Long cacheReadTokens;

    @TableField("use_time")
    @Schema(description = "使用时间")
    private Integer useTime;

    @TableField("is_stream")
    @Schema(description = "是否流式")
    private Boolean isStream;

    @TableField("channel_id")
    @Schema(description = "渠道ID")
    private Long channelId;

    @TableField("channel_name")
    @Schema(description = "渠道名称")
    private String channelName;

    @TableField("token_id")
    @Schema(description = "令牌ID")
    private Long tokenId;

    @TableField("`group`")
    @Schema(description = "分组")
    private String group;

    @TableField("ip")
    @Schema(description = "IP地址")
    private String ip;

    @TableField("request_id")
    @Schema(description = "请求ID")
    private String requestId;

    @TableField("upstream_request_id")
    @Schema(description = "上游请求ID")
    private String upstreamRequestId;

    @TableField("other")
    @Schema(description = "其他信息")
    private String other;

    @TableField("task_id")
    @Schema(description = "任务id")
    private String taskId;

    @TableField("task_status")
    @Schema(description = "任务状态0未执行，1已执行")
    private String task_status;

}
