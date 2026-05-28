package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("abilities")
public class Ability implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("`group`")
    private String group;

    @TableField("model")
    private String model;

    @TableField("channel_id")
    private Long channelId;

    @TableField("enabled")
    private Boolean enabled;

    @TableField("priority")
    private Long priority;

    @TableField("weight")
    private Integer weight;

    @TableField("tag")
    private String tag;
}
