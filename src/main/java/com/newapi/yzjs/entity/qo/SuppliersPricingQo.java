package com.newapi.yzjs.entity.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "供应商模型定价查询对象")
public class SuppliersPricingQo {

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "供应商名称")
    private String suppliersName;
}
