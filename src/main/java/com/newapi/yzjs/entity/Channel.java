package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.newapi.yzjs.handler.BigintToDateTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("channels")
@Schema(description = "渠道实体")
public class Channel extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("type")
    @Schema(description = "渠道类型")
    private Integer type;

    @TableField("`key`")
    @Schema(description = "密钥")
    private String key;

    @TableField("open_ai_organization")
    @Schema(description = "OpenAI组织ID")
    private String openAiOrganization;

    @TableField("test_model")
    @Schema(description = "测试模型")
    private String testModel;

    @TableField("`status`")
    @Schema(description = "状态")
    private Integer status;

    @TableField("`name`")
    @Schema(description = "渠道名称")
    private String name;

    @TableField("weight")
    @Schema(description = "权重")
    private Integer weight;

    @TableField(value = "created_time", typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "创建时间")
    private Date createdTime;

    @TableField(value = "test_time", typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "测试时间")
    private Date testTime;

    @TableField("response_time")
    @Schema(description = "响应时间")
    private Integer responseTime;

    @TableField("base_url")
    @Schema(description = "基础URL")
    private String baseUrl;

    @TableField("other")
    @Schema(description = "其他信息")
    private String other;

    @TableField("balance")
    @Schema(description = "余额")
    private Double balance;

    @TableField(value = "balance_updated_time", typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "余额更新时间")
    private Date balanceUpdatedTime;

    @TableField("models")
    @Schema(description = "支持的模型")
    private String models;

    @TableField("`group`")
    @Schema(description = "渠道组")
    private String group;

    @TableField("used_quota")
    @Schema(description = "已用配额")
    private Long usedQuota;

    @TableField("model_mapping")
    @Schema(description = "模型映射")
    private String modelMapping;

    @TableField("status_code_mapping")
    @Schema(description = "状态码映射")
    private String statusCodeMapping;

    @TableField("priority")
    @Schema(description = "优先级")
    private Long priority;

    @TableField("auto_ban")
    @Schema(description = "自动禁用")
    private Integer autoBan;

    @TableField("other_info")
    @Schema(description = "其他信息JSON")
    private String otherInfo;

    @TableField("tag")
    @Schema(description = "标签")
    private String tag;

    @TableField("setting")
    @Schema(description = "渠道设置")
    private String setting;

    @TableField("param_override")
    @Schema(description = "参数覆盖")
    private String paramOverride;

    @TableField("header_override")
    @Schema(description = "请求头覆盖")
    private String headerOverride;

    @TableField("remark")
    @Schema(description = "备注")
    private String remark;

    @TableField("channel_info")
    @Schema(description = "渠道信息JSON")
    private String channelInfo;

    @TableField("settings")
    @Schema(description = "渠道其他设置")
    private String settings;
}
