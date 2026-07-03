package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("model_suppliers")
@Schema(description = "模型供应商")
public class ModelSupplier extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("name")
    @Schema(description = "名称")
    private String name;

}
