package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("models")
@Schema(description = "模型")
public class Model extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("model_name")
    @Schema(description = "模型名称")
    private String modelName;

    @TableField("description")
    @Schema(description = "描述")
    private String description;

    @TableField("icon")
    @Schema(description = "图标")
    private String icon;

    @TableField("tags")
    @Schema(description = "标签")
    private String tags;

    @TableField("vendor_id")
    @Schema(description = "厂商ID")
    private Integer vendorId;

    @TableField("endpoints")
    @Schema(description = "端点")
    private String endpoints;

    @TableField("status")
    @Schema(description = "状态")
    private Integer status;

    @TableField("sync_official")
    @Schema(description = "同步官方")
    private Integer syncOfficial;

    @TableField("name_rule")
    @Schema(description = "名称规则")
    private Integer nameRule;
}
