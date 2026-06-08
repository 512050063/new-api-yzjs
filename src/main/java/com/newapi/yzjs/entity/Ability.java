package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("abilities")
@Schema(description = "能力/渠道能力")
public class Ability implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("`group`")
    @Schema(description = "分组")
    private String group;

    @TableField("model")
    @Schema(description = "模型")
    private String model;

    @TableField("channel_id")
    @Schema(description = "渠道ID")
    private Long channelId;

    @TableField("enabled")
    @Schema(description = "是否启用")
    private Boolean enabled;

    @TableField("priority")
    @Schema(description = "优先级")
    private Long priority;

    @TableField("weight")
    @Schema(description = "权重")
    private Integer weight;

    @TableField("tag")
    @Schema(description = "标签")
    private String tag;
}
