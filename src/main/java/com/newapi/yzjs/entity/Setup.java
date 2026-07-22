package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("setup")
@Schema(description = "初始化设置")
public class Setup implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "设置ID")
    private Long id;

    @TableField("version")
    @Schema(description = "版本")
    private String version;

    @TableField("initialized_at")
    @Schema(description = "初始化时间")
    private Date initializedAt;
}
