package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("channels")
public class Channel extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("type")
    private Integer type;

    @TableField("`key`")
    private String key;

    @TableField("open_ai_organization")
    private String openAiOrganization;

    @TableField("test_model")
    private String testModel;

    @TableField("`status`")
    private Integer status;

    @TableField("`name`")
    private String name;

    @TableField("weight")
    private Integer weight;

    @TableField("created_time")
    private Long createdTime;

    @TableField("test_time")
    private Long testTime;

    @TableField("response_time")
    private Integer responseTime;

    @TableField("base_url")
    private String baseUrl;

    @TableField("other")
    private String other;

    @TableField("balance")
    private Double balance;

    @TableField("balance_updated_time")
    private Long balanceUpdatedTime;

    @TableField("models")
    private String models;

    @TableField("`group`")
    private String group;

    @TableField("used_quota")
    private Long usedQuota;

    @TableField("model_mapping")
    private String modelMapping;

    @TableField("status_code_mapping")
    private String statusCodeMapping;

    @TableField("priority")
    private Long priority;

    @TableField("auto_ban")
    private Integer autoBan;

    @TableField("other_info")
    private String otherInfo;

    @TableField("tag")
    private String tag;

    @TableField("setting")
    private String setting;

    @TableField("param_override")
    private String paramOverride;

    @TableField("header_override")
    private String headerOverride;

    @TableField("remark")
    private String remark;

    @TableField("channel_info")
    private String channelInfo;

    @TableField("settings")
    private String settings;
}
