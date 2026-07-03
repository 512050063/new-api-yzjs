package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("model_groups")
@Schema(description = "模型分组")
public class ModelGroup extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("name")
    @Schema(description = "名称")
    private String name;

}
