package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.newapi.yzjs.handler.BigintToDateTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tokens")
@Schema(description = "API令牌")
public class Token extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField("`key`")
    @Schema(description = "密钥")
    private String key;

    @TableField("status")
    @Schema(description = "状态")
    private Integer status;

    @TableField("name")
    @Schema(description = "名称")
    private String name;

    @TableField(value = "created_time", typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "创建时间")
    private Date createdTime;

    @TableField(value = "accessed_time", typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "访问时间")
    private Date accessedTime;

    @TableField(value = "expired_time", typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "过期时间")
    private Date expiredTime;

    @TableField("remain_quota")
    @Schema(description = "剩余配额")
    private BigDecimal remainQuota;

    @TableField("used_quota")
    @Schema(description = "已用配额")
    private BigDecimal usedQuota;

    @TableField("unlimited_quota")
    @Schema(description = "无限配额")
    private Boolean unlimitedQuota;

    @TableField("model_limits_enabled")
    @Schema(description = "模型限制启用")
    private Boolean modelLimitsEnabled;

    @TableField("model_limits")
    @Schema(description = "模型限制")
    private String modelLimits;

    @TableField("allow_ips")
    @Schema(description = "允许IP")
    private String allowIps;

    @TableField("`group`")
    @Schema(description = "分组")
    private String group;

    @TableField("cross_group_retry")
    @Schema(description = "跨组重试")
    private Boolean crossGroupRetry;
}
