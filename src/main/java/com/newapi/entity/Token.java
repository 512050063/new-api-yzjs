package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tokens")
public class Token extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("user_id")
    private Long userId;

    @TableField("`key`")
    private String key;

    @TableField("status")
    private Integer status;

    @TableField("name")
    private String name;

    @TableField("created_time")
    private Long createdTime;

    @TableField("accessed_time")
    private Long accessedTime;

    @TableField("expired_time")
    private Long expiredTime;

    @TableField("remain_quota")
    private Long remainQuota;

    @TableField("unlimited_quota")
    private Boolean unlimitedQuota;

    @TableField("model_limits_enabled")
    private Boolean modelLimitsEnabled;

    @TableField("model_limits")
    private String modelLimits;

    @TableField("allow_ips")
    private String allowIps;

    @TableField("used_quota")
    private Long usedQuota;

    @TableField("`group`")
    private String group;

    @TableField("cross_group_retry")
    private Boolean crossGroupRetry;
}
