package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pricing")
public class Pricing extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("model_name")
    private String modelName;

    @TableField("description")
    private String description;

    @TableField("icon")
    private String icon;

    @TableField("tags")
    private String tags;

    @TableField("vendor_id")
    private Integer vendorId;

    @TableField("quota_type")
    private Integer quotaType;

    @TableField("model_ratio")
    private Double modelRatio;

    @TableField("model_price")
    private Double modelPrice;

    @TableField("owner_by")
    private String ownerBy;

    @TableField("completion_ratio")
    private Double completionRatio;

    @TableField("cache_ratio")
    private Double cacheRatio;

    @TableField("create_cache_ratio")
    private Double createCacheRatio;

    @TableField("image_ratio")
    private Double imageRatio;

    @TableField("audio_ratio")
    private Double audioRatio;

    @TableField("audio_completion_ratio")
    private Double audioCompletionRatio;

    @TableField("billing_mode")
    private String billingMode;

    @TableField("billing_expr")
    private String billingExpr;
}
