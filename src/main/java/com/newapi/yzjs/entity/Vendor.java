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
@TableName("vendors")
@Schema(description = "厂商")
public class Vendor extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("name")
    @Schema(description = "名称")
    private String name;

    @TableField("description")
    @Schema(description = "描述")
    private String description;

    @TableField("icon")
    @Schema(description = "图标")
    private String icon;

    @TableField("status")
    @Schema(description = "状态")
    private Integer status;

}
