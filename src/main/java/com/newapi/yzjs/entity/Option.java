package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("options")
@Schema(description = "选项/系统配置")
public class Option implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("`key`")
    @Schema(description = "配置键")
    private String key;

    @Schema(description = "配置值")
    private String value;
}
