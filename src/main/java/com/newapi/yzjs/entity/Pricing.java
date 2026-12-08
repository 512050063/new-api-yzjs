package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pricing")
@Schema(description = "模型定价展示表")
public class Pricing extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("model_name")
    private String modelName;

    @TableField("description")
    private String description;

    @TableField("icon")
    private String icon;

    @TableField("model_ratio")
    private Double modelRatio;

    @TableField("model_price")
    private Double modelPrice;

    @TableField("completion_ratio")
    private Double completionRatio;

    @TableField("cache_ratio")
    private Double cacheRatio;

    @TableField("billing_mode")
    private String billingMode;

    @TableField("billing_expr")
    private String billingExpr;

    @TableField("quota_type")
    private Integer quotaType;
}
