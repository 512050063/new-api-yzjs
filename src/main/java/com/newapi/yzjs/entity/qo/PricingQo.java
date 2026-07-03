package com.newapi.yzjs.entity.qo;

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
@Schema(name = "PricingQo", description = "模型定价查询对象")
public class PricingQo  implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "定价ID")
    private Long id;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "标签名称")
    private String tagName;

    @Schema(description = "供应商名称")
    private String suppliersName;

    @Schema(description = "启用的分组")
    private String groups;

    @Schema(description = "配额类型")
    private Integer quotaType;

    @Schema(description = "所有者")
    private String ownerBy;

    @Schema(description = "计费模式")
    private String billingMode;

}
