package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("task_plugin")
@Schema(description = "任务插件")
public class TaskPlugin implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("plugin_key")
    private String pluginKey;

    @TableField("name")
    private String name;

    @TableField("description")
    private String description;

    @TableField("models")
    private String models;

    @TableField("usage_fields")
    private String usageFields;

    @TableField("billing_expr")
    private String billingExpr;

    @TableField("status_endpoint")
    private String statusEndpoint;

    @TableField("adapter_type")
    private String adapterType;

    @TableField("channel_id")
    private Long channelId;

    @TableField("create_endpoint")
    private String createEndpoint;

    @TableField("extra_config")
    private String extraConfig;

    @TableField("enabled")
    private Integer enabled;

    @TableField("version")
    private String version;

    @TableField("created_at")
    private Long createdAt;

    @TableField("updated_at")
    private Long updatedAt;

    @TableField("deleted")
    private Integer deleted;
}
