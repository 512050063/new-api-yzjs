package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("model_suppliers")
@Schema(description = "模型供应商实体")
public class ModelSupplier extends BaseEntity {

    @TableField("name")
    @Schema(description = "供应商名称")
    private String name;
}
