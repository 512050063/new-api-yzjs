
package com.newapi.yzjs.entity.vo;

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
@Schema(name = "ModelSquareCompareVo", description = "模型广场平台定价与官方参考定价对比视图对象")
public class ModelSquareCompareVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "平台定价(pricing_scope=0, 计费基准)")
    private TieredPricingVo platform;

    @Schema(description = "官方参考定价(pricing_scope=-1)，可能为null")
    private TieredPricingVo official;

    @Schema(description = "是否通过official_ref_id显式关联(true=显式引用, false=按model_id/model_name自动匹配)")
    private Boolean linkedExplicitly;

}
