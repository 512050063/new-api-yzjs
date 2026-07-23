package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "PricingCompareVo", description = "定价比较视图对象")
public class PricingCompareVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "平台定价信息")
    private PricingVo pricing;

    @Schema(description = "匹配的供应商定价列表")
    private List<SuppliersPricingVo> suppliersPricingList;
}
