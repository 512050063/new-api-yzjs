package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "ModelSupplierDto", description = "模型供应商数据传输对象")
public class ModelSupplierDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模型供应商ID")
    private Long id;

    @Schema(description = "名称")
    private String name;
}
