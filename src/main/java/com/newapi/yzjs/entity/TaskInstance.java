package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.newapi.yzjs.handler.BigintToDateTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("task_instance")
@Schema(description = "任务插件实例")
public class TaskInstance {

    private Long id;

    @TableField("task_id")
    private String taskId;

    @TableField("plugin_key")
    private String pluginKey;

    @TableField("adapter_type")
    private String adapterType;

    @TableField("user_id")
    private Long userId;

    @TableField("token_id")
    private Long tokenId;

    @TableField("model_name")
    private String modelName;

    @TableField("upstream_model")
    private String upstreamModel;

    @TableField("channel_id")
    private Long channelId;

    private String status;

    @TableField("is_final")
    private Boolean isFinal;

    @TableField("result_urls")
    private String resultUrls;

    @TableField("fail_reason")
    private String failReason;

    @TableField("pre_quota")
    private BigDecimal preQuota;

    @TableField("actual_quota")
    private BigDecimal actualQuota;

    private Boolean settled;

    @TableField("pricing_context")
    private String pricingContext;

    @TableField("request_body")
    private String requestBody;

    @TableField("raw_status")
    private String rawStatus;

    @TableField(value = "created_at", typeHandler = BigintToDateTypeHandler.class)
    private Date createdAt;

    @TableField(value = "updated_at", typeHandler = BigintToDateTypeHandler.class)
    private Date updatedAt;
}
