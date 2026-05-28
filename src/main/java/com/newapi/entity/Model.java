package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("models")
public class Model extends BaseEntity implements Serializable {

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

    @TableField("endpoints")
    private String endpoints;

    @TableField("status")
    private Integer status;

    @TableField("sync_official")
    private Integer syncOfficial;

    @TableField("name_rule")
    private Integer nameRule;
}
